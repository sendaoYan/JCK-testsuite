/*
 * @test
 * @requires os.family == "linux"
 * @summary JVMTI negative contract: build a native agent from embedded C with
 *          gcc (or load the prebuilt libjvmtierror.so via -nativepath), launch
 *          a child JVM with -agentpath, and assert that deliberately wrong
 *          arguments return the spec-defined JVMTI_ERROR_* codes (INVALID_CLASS,
 *          INVALID_OBJECT, INVALID_METHODID, INVALID_LOCATION, INVALID_EVENT_TYPE,
 *          NULL_POINTER, NO_MORE_FRAMES and WRONG_PHASE).
 * @library /lib
 * @modules jdk.compiler
 * @run main/othervm JvmtiErrorTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JvmtiErrorTest {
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
    // Embedded C agent (identical to jvmtierror.c in this directory)
    // ------------------------------------------------------------------
    static final String AGENT_SRC =
        "/*\n" +
        " * JVMTI agent: negative (error-return) observations.\n" +
        " *\n" +
        " * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe\n" +
        " * class ErrorProbe declares a native method probe() implemented here; the\n" +
        " * agent records, for a series of deliberately wrong arguments, the exact\n" +
        " * JVMTI_ERROR_* code returned (every key is emitted exactly once):\n" +
        " *\n" +
        " *   onload=yes                        Agent_OnLoad entered and returned JNI_OK\n" +
        " *   onload.currentthread.rc=<err>     GetCurrentThread in OnLoad (expect WRONG_PHASE=112)\n" +
        " *   addcaps.rc=<err>                  AddCapabilities return code (expect NONE=0)\n" +
        " *   neg.getsig.null=<err>             GetClassSignature(NULL) (expect INVALID_CLASS=21)\n" +
        " *   neg.gettag.null=<err>             GetTag(NULL) (expect INVALID_OBJECT=20)\n" +
        " *   neg.settag.null=<err>             SetTag(NULL) (expect INVALID_OBJECT=20)\n" +
        " *   neg.getmethodname.null=<err>      GetMethodName(NULL) (expect INVALID_METHODID=23)\n" +
        " *   neg.setbp.null=<err>              SetBreakpoint(NULL,0) (expect INVALID_METHODID=23)\n" +
        " *   neg.getln.null=<err>              GetLineNumberTable(NULL) (expect INVALID_METHODID=23)\n" +
        " *   neg.ismethodobsolete.null=<err>   IsMethodObsolete(NULL) (expect INVALID_METHODID=23)\n" +
        " *   neg.redefine.nullclass=<err>      RedefineClasses(NULL klass) (expect INVALID_CLASS=21)\n" +
        " *   neg.retransform.nullclass=<err>   RetransformClasses(NULL class) (expect INVALID_CLASS=21)\n" +
        " *   neg.setevent.bad=<err>            SetEventNotificationMode(bad type) (expect INVALID_EVENT_TYPE=102)\n" +
        " *   neg.getversion.null=<err>         GetVersionNumber(NULL) (expect NULL_POINTER=100)\n" +
        " *   neg.setbp.badloc=<err>            SetBreakpoint(method, bogus location) (expect INVALID_LOCATION=24)\n" +
        " *   neg.getlocalint.deep=<err>        GetLocalInt(current, depth=1000) (expect NO_MORE_FRAMES=31)\n" +
        " *   unload=yes                        Agent_OnUnload entered at VM shutdown\n" +
        " *\n" +
        " * Capability-gated functions are only probed after their capabilities are\n" +
        " * acquired in Agent_OnLoad, so the parameter error (not MUST_POSSESS_CAPABILITY)\n" +
        " * is what is observed.  Compiled at run time against the JDK under test's own\n" +
        " * jvmti.h; see JvmtiErrorTest.java for the Java side.\n" +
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
        "static void emitint(const char* key, jint value) {\n" +
        "    char number[64];\n" +
        "    snprintf(number, sizeof number, \"%d\", (int)value);\n" +
        "    emit(key, number);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {\n" +
        "    jvmtiEnv* jvmti = NULL;\n" +
        "    jvmtiCapabilities caps;\n" +
        "    jthread current = NULL;\n" +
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
        "    rc = (*jvmti)->GetCurrentThread(jvmti, &current);\n" +
        "    emitint(\"onload.currentthread.rc\", rc);\n" +
        "\n" +
        "    memset(&caps, 0, sizeof caps);\n" +
        "    caps.can_tag_objects = 1;\n" +
        "    caps.can_generate_breakpoint_events = 1;\n" +
        "    caps.can_access_local_variables = 1;\n" +
        "    caps.can_get_line_numbers = 1;\n" +
        "    caps.can_redefine_classes = 1;\n" +
        "    caps.can_retransform_classes = 1;\n" +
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
        "JNIEXPORT void JNICALL Java_ErrorProbe_probe(JNIEnv* env, jclass klass) {\n" +
        "    jvmtiEnv* j = g_jvmti;\n" +
        "    jint i = 0;\n" +
        "    jint count = 0;\n" +
        "    jlong l = 0;\n" +
        "    jboolean isobsolete = JNI_FALSE;\n" +
        "    char* signature = NULL;\n" +
        "    jvmtiLineNumberEntry* lnt = NULL;\n" +
        "    jvmtiClassDefinition def;\n" +
        "    jclass nullclass = NULL;\n" +
        "    jthread current = NULL;\n" +
        "    jmethodID mid = NULL;\n" +
        "    jint rc;\n" +
        "\n" +
        "    if (j == NULL) return;\n" +
        "\n" +
        "    rc = (*j)->GetClassSignature(j, NULL, &signature, NULL);\n" +
        "    emitint(\"neg.getsig.null\", rc);\n" +
        "\n" +
        "    rc = (*j)->GetTag(j, NULL, &l);\n" +
        "    emitint(\"neg.gettag.null\", rc);\n" +
        "    rc = (*j)->SetTag(j, NULL, 1);\n" +
        "    emitint(\"neg.settag.null\", rc);\n" +
        "\n" +
        "    rc = (*j)->GetMethodName(j, NULL, NULL, NULL, NULL);\n" +
        "    emitint(\"neg.getmethodname.null\", rc);\n" +
        "\n" +
        "    rc = (*j)->SetBreakpoint(j, NULL, 0);\n" +
        "    emitint(\"neg.setbp.null\", rc);\n" +
        "\n" +
        "    rc = (*j)->GetLineNumberTable(j, NULL, &count, &lnt);\n" +
        "    emitint(\"neg.getln.null\", rc);\n" +
        "\n" +
        "    rc = (*j)->IsMethodObsolete(j, NULL, &isobsolete);\n" +
        "    emitint(\"neg.ismethodobsolete.null\", rc);\n" +
        "\n" +
        "    memset(&def, 0, sizeof def);\n" +
        "    def.klass = NULL;\n" +
        "    def.class_byte_count = 0;\n" +
        "    def.class_bytes = NULL;\n" +
        "    rc = (*j)->RedefineClasses(j, 1, &def);\n" +
        "    emitint(\"neg.redefine.nullclass\", rc);\n" +
        "\n" +
        "    rc = (*j)->RetransformClasses(j, 1, &nullclass);\n" +
        "    emitint(\"neg.retransform.nullclass\", rc);\n" +
        "\n" +
        "    rc = (*j)->SetEventNotificationMode(j, JVMTI_ENABLE,\n" +
        "                                        JVMTI_MAX_EVENT_TYPE_VAL + 1, NULL);\n" +
        "    emitint(\"neg.setevent.bad\", rc);\n" +
        "\n" +
        "    rc = (*j)->GetVersionNumber(j, NULL);\n" +
        "    emitint(\"neg.getversion.null\", rc);\n" +
        "\n" +
        "    mid = (*env)->GetStaticMethodID(env, klass, \"probe\", \"()V\");\n" +
        "    if (mid != NULL) {\n" +
        "        rc = (*j)->SetBreakpoint(j, mid, 999999);\n" +
        "        emitint(\"neg.setbp.badloc\", rc);\n" +
        "    }\n" +
        "\n" +
        "    if ((*j)->GetCurrentThread(j, &current) == JVMTI_ERROR_NONE && current != NULL) {\n" +
        "        rc = (*j)->GetLocalInt(j, current, 1000, 0, &i);\n" +
        "        emitint(\"neg.getlocalint.deep\", rc);\n" +
        "    }\n" +
        "}\n";

    static final String PROBE_SRC =
        "public class ErrorProbe {\n" +
        "    static native void probe();\n" +
        "    public static void main(String[] args) {\n" +
        "        probe();\n" +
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
        Path dir = Files.createTempDirectory("jvmti-error");
        try {
            Path agentSo = buildAgent(dir, "jvmtierror");
            compileProbe(dir, "ErrorProbe", PROBE_SRC);

            Path outFile = dir.resolve("agent.out");
            String output = launchChild(dir, agentSo, outFile, "ErrorProbe");
            check(output.contains("probe-ok"), "debuggee main executed to completion");

            Map<String, String> props = parse(outFile);
            check("yes".equals(prop(props, "onload")), "Agent_OnLoad invoked");
            check("yes".equals(prop(props, "unload")), "Agent_OnUnload invoked at shutdown");
            check(intProp(props, "addcaps.rc") == 0,
                    "AddCapabilities returns JVMTI_ERROR_NONE (0)");

            check(intProp(props, "onload.currentthread.rc") == 112,
                    "GetCurrentThread in OnLoad returns JVMTI_ERROR_WRONG_PHASE (112)");

            check(intProp(props, "neg.getsig.null") == 21,
                    "GetClassSignature(NULL) returns JVMTI_ERROR_INVALID_CLASS (21)");
            check(intProp(props, "neg.gettag.null") == 20,
                    "GetTag(NULL) returns JVMTI_ERROR_INVALID_OBJECT (20)");
            check(intProp(props, "neg.settag.null") == 20,
                    "SetTag(NULL) returns JVMTI_ERROR_INVALID_OBJECT (20)");
            check(intProp(props, "neg.getmethodname.null") == 23,
                    "GetMethodName(NULL) returns JVMTI_ERROR_INVALID_METHODID (23)");
            check(intProp(props, "neg.setbp.null") == 23,
                    "SetBreakpoint(NULL) returns JVMTI_ERROR_INVALID_METHODID (23)");
            check(intProp(props, "neg.getln.null") == 23,
                    "GetLineNumberTable(NULL) returns JVMTI_ERROR_INVALID_METHODID (23)");
            check(intProp(props, "neg.ismethodobsolete.null") == 23,
                    "IsMethodObsolete(NULL) returns JVMTI_ERROR_INVALID_METHODID (23)");
            check(intProp(props, "neg.redefine.nullclass") == 21,
                    "RedefineClasses(NULL klass) returns JVMTI_ERROR_INVALID_CLASS (21)");
            check(intProp(props, "neg.retransform.nullclass") == 21,
                    "RetransformClasses(NULL class) returns JVMTI_ERROR_INVALID_CLASS (21)");
            check(intProp(props, "neg.setevent.bad") == 102,
                    "SetEventNotificationMode(bad type) returns JVMTI_ERROR_INVALID_EVENT_TYPE (102)");
            check(intProp(props, "neg.getversion.null") == 100,
                    "GetVersionNumber(NULL) returns JVMTI_ERROR_NULL_POINTER (100)");
            check(intProp(props, "neg.setbp.badloc") == 24,
                    "SetBreakpoint(method, bogus location) returns JVMTI_ERROR_INVALID_LOCATION (24)");
            check(intProp(props, "neg.getlocalint.deep") == 31,
                    "GetLocalInt(depth=1000) returns JVMTI_ERROR_NO_MORE_FRAMES (31)");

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
