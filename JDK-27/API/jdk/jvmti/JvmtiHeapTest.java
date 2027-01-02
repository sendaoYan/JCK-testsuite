/*
 * @test
 * @requires os.family == "linux"
 * @summary JVMTI heap tagging contract: build a native agent from embedded C
 *          with gcc (or load the prebuilt libjvmtiheap.so via -nativepath),
 *          launch a child JVM with -agentpath, and assert SetTag/GetTag,
 *          IterateOverHeap(JVMTI_HEAP_OBJECT_TAGGED) and GetObjectsWithTags
 *          under the can_tag_objects capability.
 * @library /lib
 * @modules jdk.compiler
 * @run main/othervm JvmtiHeapTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JvmtiHeapTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean gccAvailable() {
        try {
            Process p = new ProcessBuilder("gcc", "--version").redirectErrorStream(true).start();
            try { p.getOutputStream().close(); } catch (Exception ignore) { }
            java.io.InputStream in = p.getInputStream();
            byte[] buf = new byte[1024];
            while (in.read(buf) != -1) { }
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Embedded C agent (identical to jvmtiheap.c in this directory)
    // ------------------------------------------------------------------
    static final String AGENT_SRC =
        "/*\n" +
        " * JVMTI agent: heap object tagging observations (SetTag / GetTag /\n" +
        " * IterateOverHeap / GetObjectsWithTags).\n" +
        " *\n" +
        " * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe\n" +
        " * class HeapProbe declares native methods implemented here; inside those\n" +
        " * live-phase calls the agent records (every key is emitted exactly once):\n" +
        " *\n" +
        " *   onload=yes                    Agent_OnLoad entered and returned JNI_OK\n" +
        " *   addcaps.rc=<jvmtiError>       AddCapabilities(can_tag_objects) return code\n" +
        " *   untagged.value=<jlong>        GetTag on a fresh object (expect default 0)\n" +
        " *   roundtrip.set.rc=<jvmtiError> SetTag(object, 12345) return code\n" +
        " *   roundtrip.get.rc=<jvmtiError> GetTag(object) return code after SetTag\n" +
        " *   roundtrip.value=<jlong>       the tag read back (expect 12345)\n" +
        " *   tagged.value=<jlong>          GetTag on the now-tagged object (expect 12345)\n" +
        " *   other.set.rc=<jvmtiError>     SetTag(array, 54321) return code\n" +
        " *   other.value=<jlong>           GetTag on the array (expect 54321)\n" +
        " *   iterate.rc=<jvmtiError>       IterateOverHeap(JVMTI_HEAP_OBJECT_TAGGED) return code\n" +
        " *   iterate.count=<jlong>         number of tagged objects visited\n" +
        " *   iterate.tag12345=<jlong>      tagged objects carrying tag 12345\n" +
        " *   iterate.tag54321=<jlong>      tagged objects carrying tag 54321\n" +
        " *   gowt.rc=<jvmtiError>          GetObjectsWithTags({12345}) return code\n" +
        " *   gowt.count=<jint>             number of objects returned\n" +
        " *   gowt.tag=<jlong>              tag of the first returned object (expect 12345)\n" +
        " *   unload=yes                    Agent_OnUnload entered at VM shutdown\n" +
        " *\n" +
        " * SetTag / GetTag / IterateOverHeap / GetObjectsWithTags all require the\n" +
        " * can_tag_objects capability, acquired in Agent_OnLoad (and the environment is\n" +
        " * stashed in a global so the live-phase native methods reuse it).\n" +
        " *\n" +
        " * Compiled at run time against the JDK under test's own jvmti.h; see\n" +
        " * JvmtiHeapTest.java for the Java side.  All JVMTI-allocated buffers are\n" +
        " * released with Deallocate per the specification.\n" +
        " */\n" +
        "#include <jvmti.h>\n" +
        "#include <stdio.h>\n" +
        "#include <string.h>\n" +
        "\n" +
        "static char g_outpath[4096];\n" +
        "static jvmtiEnv* g_jvmti;\n" +
        "\n" +
        "static void emit(const char* key, const char* value) {\n" +
        "    FILE* f = fopen(g_outpath, \"a\");\n" +
        "    if (f == NULL) return;\n" +
        "    fprintf(f, \"%s=%s\\n\", key, value);\n" +
        "    fclose(f);\n" +
        "}\n" +
        "\n" +
        "static void emitlong(const char* key, jlong value) {\n" +
        "    char number[64];\n" +
        "    snprintf(number, sizeof number, \"%lld\", (long long)value);\n" +
        "    emit(key, number);\n" +
        "}\n" +
        "\n" +
        "static void emitint(const char* key, jint value) {\n" +
        "    char number[64];\n" +
        "    snprintf(number, sizeof number, \"%d\", (int)value);\n" +
        "    emit(key, number);\n" +
        "}\n" +
        "\n" +
        "typedef struct {\n" +
        "    jlong total;\n" +
        "    jlong with12345;\n" +
        "    jlong with54321;\n" +
        "} heap_data_t;\n" +
        "\n" +
        "static jvmtiIterationControl JNICALL onHeapObject(jlong class_tag, jlong size,\n" +
        "                                                  jlong* tag_ptr, void* user_data) {\n" +
        "    heap_data_t* d = (heap_data_t*)user_data;\n" +
        "    (void)class_tag; (void)size;\n" +
        "    d->total++;\n" +
        "    if (tag_ptr != NULL) {\n" +
        "        if (*tag_ptr == 12345L) d->with12345++;\n" +
        "        else if (*tag_ptr == 54321L) d->with54321++;\n" +
        "    }\n" +
        "    return JVMTI_ITERATION_CONTINUE;\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {\n" +
        "    jvmtiEnv* jvmti = NULL;\n" +
        "    jvmtiCapabilities caps;\n" +
        "    jint rc;\n" +
        "    (void)reserved;\n" +
        "\n" +
        "    if (options != NULL && options[0] != '\\0') {\n" +
        "        strncpy(g_outpath, options, sizeof g_outpath - 1);\n" +
        "        g_outpath[sizeof g_outpath - 1] = '\\0';\n" +
        "    } else {\n" +
        "        strcpy(g_outpath, \"agent.out\");\n" +
        "    }\n" +
        "    if ((*vm)->GetEnv(vm, (void**)&jvmti, JVMTI_VERSION_1_2) != JNI_OK)\n" +
        "        return JNI_ERR;\n" +
        "    g_jvmti = jvmti;\n" +
        "    emit(\"onload\", \"yes\");\n" +
        "\n" +
        "    memset(&caps, 0, sizeof caps);\n" +
        "    caps.can_tag_objects = 1;\n" +
        "    rc = (*jvmti)->AddCapabilities(jvmti, &caps);\n" +
        "    emitint(\"addcaps.rc\", rc);\n" +
        "\n" +
        "    return JNI_OK;\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {\n" +
        "    (void)vm;\n" +
        "    emit(\"unload\", \"yes\");\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_getUntagged(JNIEnv* env, jclass klass, jobject object) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jlong value = 0;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    if ((*jvmti)->GetTag(jvmti, object, &value) == JVMTI_ERROR_NONE)\n" +
        "        emitlong(\"untagged.value\", value);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_setGetTag(JNIEnv* env, jclass klass, jobject object, jlong tag) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jlong readback = 0;\n" +
        "    jint rc;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    rc = (*jvmti)->SetTag(jvmti, object, tag);\n" +
        "    emitint(\"roundtrip.set.rc\", rc);\n" +
        "    rc = (*jvmti)->GetTag(jvmti, object, &readback);\n" +
        "    emitint(\"roundtrip.get.rc\", rc);\n" +
        "    emitlong(\"roundtrip.value\", readback);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_getTagged(JNIEnv* env, jclass klass, jobject object) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jlong value = 0;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    if ((*jvmti)->GetTag(jvmti, object, &value) == JVMTI_ERROR_NONE)\n" +
        "        emitlong(\"tagged.value\", value);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_tagOther(JNIEnv* env, jclass klass, jobject object, jlong tag) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jlong readback = 0;\n" +
        "    jint rc;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    rc = (*jvmti)->SetTag(jvmti, object, tag);\n" +
        "    emitint(\"other.set.rc\", rc);\n" +
        "    if ((*jvmti)->GetTag(jvmti, object, &readback) == JVMTI_ERROR_NONE)\n" +
        "        emitlong(\"other.value\", readback);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_iterateTagged(JNIEnv* env, jclass klass) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    heap_data_t data;\n" +
        "    jint rc;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    memset(&data, 0, sizeof data);\n" +
        "    rc = (*jvmti)->IterateOverHeap(jvmti, JVMTI_HEAP_OBJECT_TAGGED,\n" +
        "                                   onHeapObject, &data);\n" +
        "    emitint(\"iterate.rc\", rc);\n" +
        "    emitlong(\"iterate.count\", data.total);\n" +
        "    emitlong(\"iterate.tag12345\", data.with12345);\n" +
        "    emitlong(\"iterate.tag54321\", data.with54321);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_HeapProbe_getObjectsWithTag(JNIEnv* env, jclass klass, jlong tag) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jint count = 0;\n" +
        "    jobject* objects = NULL;\n" +
        "    jlong* tags = NULL;\n" +
        "    jint rc;\n" +
        "    (void)env; (void)klass;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    rc = (*jvmti)->GetObjectsWithTags(jvmti, 1, &tag, &count, &objects, &tags);\n" +
        "    emitint(\"gowt.rc\", rc);\n" +
        "    emitint(\"gowt.count\", count);\n" +
        "    if (rc == JVMTI_ERROR_NONE && count > 0 && tags != NULL) {\n" +
        "        emitlong(\"gowt.tag\", tags[0]);\n" +
        "    } else {\n" +
        "        emitlong(\"gowt.tag\", -1);\n" +
        "    }\n" +
        "    if (objects != NULL)\n" +
        "        (*jvmti)->Deallocate(jvmti, (unsigned char*)objects);\n" +
        "    if (tags != NULL)\n" +
        "        (*jvmti)->Deallocate(jvmti, (unsigned char*)tags);\n" +
        "}\n";

    static final String PROBE_SRC =
        "public class HeapProbe {\n" +
        "    static native void getUntagged(Object o);\n" +
        "    static native void setGetTag(Object o, long tag);\n" +
        "    static native void getTagged(Object o);\n" +
        "    static native void tagOther(Object o, long tag);\n" +
        "    static native void iterateTagged();\n" +
        "    static native void getObjectsWithTag(long tag);\n" +
        "    public static void main(String[] args) {\n" +
        "        Object a = new Object();\n" +
        "        int[] arr = new int[16];\n" +
        "        getUntagged(a);\n" +
        "        setGetTag(a, 12345L);\n" +
        "        getTagged(a);\n" +
        "        tagOther(arr, 54321L);\n" +
        "        iterateTagged();\n" +
        "        getObjectsWithTag(12345L);\n" +
        "        System.out.println(\"probe-ok\");\n" +
        "    }\n" +
        "}\n";

    // ------------------------------------------------------------------
    // Build / launch helpers
    // ------------------------------------------------------------------
    static Path jdkHome() {
        Path p = Paths.get(System.getProperty("java.home"));
        return p.endsWith("jre") ? p.getParent() : p;
    }

    static Path javaBinary() {
        return Paths.get(System.getProperty("java.home")).resolve("bin").resolve("java");
    }

    static Path javacBinary() {
        return jdkHome().resolve("bin").resolve("javac");
    }

    static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        return out.toByteArray();
    }

    static String runCollect(ProcessBuilder pb) throws Exception {
        pb.redirectErrorStream(true);
        Process p = pb.start();
        byte[] all = readAll(p.getInputStream());
        if (!p.waitFor(120, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("process did not finish within 120s");
        }
        String out = new String(all, "UTF-8");
        if (p.exitValue() != 0)
            throw new AssertionError("process failed rc=" + p.exitValue() + " output: " + out);
        return out;
    }

    static Path buildAgent(Path dir, String name) throws Exception {
        String nativepath = System.getProperty("test.nativepath");
        if (nativepath != null) {
            Path pre = Paths.get(nativepath).resolve(System.mapLibraryName(name));
            if (!Files.exists(pre))
                throw new AssertionError("test.nativepath set but no " + System.mapLibraryName(name)
                        + " (run: make native)");
            return pre.toAbsolutePath();
        }
        if (!gccAvailable())
            throw new jtreg.SkippedException("no C compiler (gcc) available; JVMTI agent cannot be built");
        Path cFile = dir.resolve(name + ".c");
        Files.write(cFile, AGENT_SRC.getBytes("UTF-8"));
        Path so = dir.resolve(System.mapLibraryName(name));
        Path inc = jdkHome().resolve("include");
        runCollect(new ProcessBuilder("gcc", "-Wall", "-Wextra", "-shared", "-fPIC",
                "-I" + inc, "-I" + inc.resolve("linux"),
                "-o", so.toString(), cFile.toString()));
        return so;
    }

    static void compileProbe(Path dir, String className, String source, String... extra) throws Exception {
        Path src = dir.resolve(className + ".java");
        Files.write(src, source.getBytes("UTF-8"));
        List<String> cmd = new ArrayList<>();
        cmd.add(javacBinary().toString());
        cmd.add("-d");
        cmd.add(dir.toString());
        for (String a : extra) cmd.add(a);
        cmd.add(src.toString());
        runCollect(new ProcessBuilder(cmd));
    }

    static String launchChild(Path dir, Path agentSo, Path outFile, String mainClass) throws Exception {
        Files.deleteIfExists(outFile);
        ProcessBuilder child = new ProcessBuilder(javaBinary().toString(),
                "-agentpath:" + agentSo + "=" + outFile,
                "-cp", dir.toString(), mainClass);
        child.redirectErrorStream(true);
        Process p = child.start();
        byte[] out = readAll(p.getInputStream());
        if (!p.waitFor(120, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("child JVM did not finish within 120s");
        }
        return new String(out, "UTF-8");
    }

    static String prop(Map<String, String> m, String k) {
        return m.getOrDefault(k, "");
    }

    static int intProp(Map<String, String> m, String k) {
        try { return Integer.parseInt(m.get(k)); } catch (Exception e) { return -1; }
    }

    static long longProp(Map<String, String> m, String k) {
        try { return Long.parseLong(m.get(k)); } catch (Exception e) { return -1; }
    }

    static Map<String, String> parse(Path file) throws Exception {
        Map<String, String> m = new LinkedHashMap<>();
        if (!Files.exists(file)) return m;
        for (String line : Files.readAllLines(file)) {
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            m.put(line.substring(0, eq), line.substring(eq + 1));
        }
        return m;
    }

    // ------------------------------------------------------------------
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvmti-heap");
        try {
            Path agentSo = buildAgent(dir, "jvmtiheap");
            compileProbe(dir, "HeapProbe", PROBE_SRC);

            Path outFile = dir.resolve("agent.out");
            String output = launchChild(dir, agentSo, outFile, "HeapProbe");
            check(output.contains("probe-ok"), "debuggee main executed to completion");

            Map<String, String> props = parse(outFile);
            check("yes".equals(prop(props, "onload")), "Agent_OnLoad invoked");
            check("yes".equals(prop(props, "unload")), "Agent_OnUnload invoked at shutdown");
            check(intProp(props, "addcaps.rc") == 0,
                    "AddCapabilities(can_tag_objects) returns JVMTI_ERROR_NONE (0)");

            check(longProp(props, "untagged.value") == 0L,
                    "GetTag on an untagged object returns the default tag 0");
            check(intProp(props, "roundtrip.set.rc") == 0,
                    "SetTag returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "roundtrip.get.rc") == 0,
                    "GetTag returns JVMTI_ERROR_NONE (0)");
            check(longProp(props, "roundtrip.value") == 12345L,
                    "GetTag returns the tag set by SetTag (12345)");
            check(longProp(props, "tagged.value") == 12345L,
                    "GetTag on the tagged object returns 12345");
            check(intProp(props, "other.set.rc") == 0,
                    "SetTag on a second object returns JVMTI_ERROR_NONE (0)");
            check(longProp(props, "other.value") == 54321L,
                    "GetTag on the array returns 54321");

            check(intProp(props, "iterate.rc") == 0,
                    "IterateOverHeap(JVMTI_HEAP_OBJECT_TAGGED) returns JVMTI_ERROR_NONE (0)");
            check(longProp(props, "iterate.count") >= 2,
                    "IterateOverHeap visits the two tagged objects");
            check(longProp(props, "iterate.tag12345") >= 1,
                    "IterateOverHeap sees the object tagged 12345");
            check(longProp(props, "iterate.tag54321") >= 1,
                    "IterateOverHeap sees the object tagged 54321");

            check(intProp(props, "gowt.rc") == 0,
                    "GetObjectsWithTags returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "gowt.count") >= 1,
                    "GetObjectsWithTags({12345}) returns at least one object");
            check(longProp(props, "gowt.tag") == 12345L,
                    "GetObjectsWithTags returns the queried tag 12345");

            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteTree(dir);
        }
    }

    static void deleteTree(Path root) throws java.io.IOException {
        if (root == null || !Files.exists(root)) return;
        Files.walk(root).sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
            try { Files.deleteIfExists(p); } catch (java.io.IOException ignore) { }
        });
    }
}
