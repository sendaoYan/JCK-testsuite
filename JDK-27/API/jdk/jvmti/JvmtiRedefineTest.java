/*
 * @test
 * @requires os.family == "linux"
 * @summary JVMTI class redefinition / retransformation contract: build a native
 *          agent from embedded C with gcc (or load the prebuilt libjvmtiredefine.so
 *          via -nativepath), launch a child JVM with -agentpath, redefine the
 *          running probe class with different bytecode so its method returns a
 *          new value, and assert RedefineClasses, RetransformClasses and the
 *          ClassFileLoadHook callback (class_being_redefined semantics).
 * @library /lib
 * @modules jdk.compiler
 * @run main/othervm JvmtiRedefineTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JvmtiRedefineTest {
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
    // Embedded C agent (identical to jvmtiredefine.c in this directory)
    // ------------------------------------------------------------------
    static final String AGENT_SRC =
        "/*\n" +
        " * JVMTI agent: class redefinition / retransformation observations\n" +
        " * (RedefineClasses / RetransformClasses / ClassFileLoadHook).\n" +
        " *\n" +
        " * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe\n" +
        " * class RedefProbe declares native methods redefine(path) and retransform()\n" +
        " * implemented here; the agent records (every key is emitted exactly once):\n" +
        " *\n" +
        " *   onload=yes                    Agent_OnLoad entered and returned JNI_OK\n" +
        " *   addcaps.rc=<jvmtiError>       AddCapabilities return code (expect NONE=0)\n" +
        " *   redefine.rc=<jvmtiError>      RedefineClasses(new bytes) return code (expect NONE=0)\n" +
        " *   retransform.rc=<jvmtiError>   RetransformClasses([klass]) return code (expect NONE=0)\n" +
        " *   hook.initial=<jint>           ClassFileLoadHook calls for RedefProbe with\n" +
        " *                                 class_being_redefined == NULL (initial load)\n" +
        " *   hook.redefined=<jint>         ClassFileLoadHook calls for RedefProbe with\n" +
        " *                                 class_being_redefined != NULL (redefine/retransform)\n" +
        " *   unload=yes                    Agent_OnUnload entered at VM shutdown\n" +
        " *\n" +
        " * RedefineClasses replaces the in-memory class with the bytes read from the\n" +
        " * path passed to redefine(); the probe compiles two versions of RedefProbe, one\n" +
        " * whose value() returns 111 (the running class) and one whose value() returns\n" +
        " * 222 (the redefinition bytes), so the behavioural effect is observable as\n" +
        " * \"after=222\".  RetransformClasses then re-fires ClassFileLoadHook with\n" +
        " * class_being_redefined set.\n" +
        " *\n" +
        " * Compiled at run time against the JDK under test's own jvmti.h; see\n" +
        " * JvmtiRedefineTest.java for the Java side.\n" +
        " */\n" +
        "#include <jvmti.h>\n" +
        "#include <stdio.h>\n" +
        "#include <stdlib.h>\n" +
        "#include <string.h>\n" +
        "\n" +
        "static char g_outpath[4096];\n" +
        "static jvmtiEnv* g_jvmti;\n" +
        "static jint g_hook_initial;\n" +
        "static jint g_hook_redefined;\n" +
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
        "static void JNICALL onClassFileLoadHook(jvmtiEnv* jvmti, JNIEnv* env,\n" +
        "                                        jclass being_redefined, jobject loader,\n" +
        "                                        const char* name, jobject protection_domain,\n" +
        "                                        jint class_data_len,\n" +
        "                                        const unsigned char* class_data,\n" +
        "                                        jint* new_class_data_len,\n" +
        "                                        unsigned char** new_class_data) {\n" +
        "    (void)jvmti; (void)env; (void)loader; (void)protection_domain;\n" +
        "    (void)class_data_len; (void)class_data;\n" +
        "    (void)new_class_data_len; (void)new_class_data;\n" +
        "\n" +
        "    if (name == NULL || strcmp(name, \"RedefProbe\") != 0)\n" +
        "        return;\n" +
        "    if (being_redefined == NULL)\n" +
        "        g_hook_initial++;\n" +
        "    else\n" +
        "        g_hook_redefined++;\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {\n" +
        "    jvmtiEnv* jvmti = NULL;\n" +
        "    jvmtiCapabilities caps;\n" +
        "    jvmtiEventCallbacks callbacks;\n" +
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
        "    caps.can_redefine_classes = 1;\n" +
        "    caps.can_retransform_classes = 1;\n" +
        "    caps.can_generate_all_class_hook_events = 1;\n" +
        "    rc = (*jvmti)->AddCapabilities(jvmti, &caps);\n" +
        "    emitint(\"addcaps.rc\", rc);\n" +
        "\n" +
        "    memset(&callbacks, 0, sizeof callbacks);\n" +
        "    callbacks.ClassFileLoadHook = onClassFileLoadHook;\n" +
        "    (*jvmti)->SetEventCallbacks(jvmti, &callbacks, sizeof callbacks);\n" +
        "    (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,\n" +
        "                                       JVMTI_EVENT_CLASS_FILE_LOAD_HOOK, NULL);\n" +
        "\n" +
        "    return JNI_OK;\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {\n" +
        "    (void)vm;\n" +
        "    emitint(\"hook.initial\", g_hook_initial);\n" +
        "    emitint(\"hook.redefined\", g_hook_redefined);\n" +
        "    emit(\"unload\", \"yes\");\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_RedefProbe_redefine(JNIEnv* env, jclass klass, jstring path) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    const char* cpath;\n" +
        "    FILE* f;\n" +
        "    long size;\n" +
        "    unsigned char* bytes;\n" +
        "    jvmtiClassDefinition def;\n" +
        "    jint rc;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    cpath = (*env)->GetStringUTFChars(env, path, NULL);\n" +
        "    if (cpath == NULL)\n" +
        "        return;\n" +
        "    f = fopen(cpath, \"rb\");\n" +
        "    if (f == NULL) {\n" +
        "        emit(\"redefine.read\", \"fail\");\n" +
        "        (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "        return;\n" +
        "    }\n" +
        "    if (fseek(f, 0, SEEK_END) != 0) {\n" +
        "        fclose(f);\n" +
        "        emit(\"redefine.read\", \"fail\");\n" +
        "        (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "        return;\n" +
        "    }\n" +
        "    size = ftell(f);\n" +
        "    rewind(f);\n" +
        "    if (size <= 0) {\n" +
        "        fclose(f);\n" +
        "        emit(\"redefine.read\", \"fail\");\n" +
        "        (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "        return;\n" +
        "    }\n" +
        "    bytes = (unsigned char*)malloc((size_t)size);\n" +
        "    if (bytes == NULL) {\n" +
        "        fclose(f);\n" +
        "        emit(\"redefine.read\", \"fail\");\n" +
        "        (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "        return;\n" +
        "    }\n" +
        "    if (fread(bytes, 1, (size_t)size, f) != (size_t)size) {\n" +
        "        free(bytes);\n" +
        "        fclose(f);\n" +
        "        emit(\"redefine.read\", \"fail\");\n" +
        "        (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "        return;\n" +
        "    }\n" +
        "    fclose(f);\n" +
        "    (*env)->ReleaseStringUTFChars(env, path, cpath);\n" +
        "\n" +
        "    def.klass = klass;\n" +
        "    def.class_byte_count = (jint)size;\n" +
        "    def.class_bytes = bytes;\n" +
        "    rc = (*jvmti)->RedefineClasses(jvmti, 1, &def);\n" +
        "    emitint(\"redefine.rc\", rc);\n" +
        "    free(bytes);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_RedefProbe_retransform(JNIEnv* env, jclass klass) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jclass classes[1];\n" +
        "    jint rc;\n" +
        "    (void)env;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    classes[0] = klass;\n" +
        "    rc = (*jvmti)->RetransformClasses(jvmti, 1, classes);\n" +
        "    emitint(\"retransform.rc\", rc);\n" +
        "}\n";

    // The running probe (value() == 111) and the redefinition bytes
    // (value() == 222); both declare the same native methods.
    static final String PROBE_SRC_A =
        "public class RedefProbe {\n" +
        "    static native void redefine(String path);\n" +
        "    static native void retransform();\n" +
        "    static int value() { return 111; }\n" +
        "    public static void main(String[] args) {\n" +
        "        System.out.println(\"before=\" + value());\n" +
        "        redefine(args[0]);\n" +
        "        System.out.println(\"after=\" + value());\n" +
        "        retransform();\n" +
        "        System.out.println(\"done\");\n" +
        "    }\n" +
        "}\n";

    static final String PROBE_SRC_B =
        "public class RedefProbe {\n" +
        "    static native void redefine(String path);\n" +
        "    static native void retransform();\n" +
        "    static int value() { return 222; }\n" +
        "    public static void main(String[] args) {\n" +
        "        System.out.println(\"before=\" + value());\n" +
        "        redefine(args[0]);\n" +
        "        System.out.println(\"after=\" + value());\n" +
        "        retransform();\n" +
        "        System.out.println(\"done\");\n" +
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

    static void compileTo(Path outDir, String className, String source) throws Exception {
        Files.createDirectories(outDir);
        Path src = outDir.resolve(className + ".java");
        Files.write(src, source.getBytes("UTF-8"));
        runCollect(new ProcessBuilder(javacBinary().toString(),
                "-d", outDir.toString(), src.toString()));
    }

    static String launchChild(Path dir, Path agentSo, Path outFile, String mainClass,
                              String redefClassPath) throws Exception {
        Files.deleteIfExists(outFile);
        ProcessBuilder child = new ProcessBuilder(javaBinary().toString(),
                "-agentpath:" + agentSo + "=" + outFile,
                "-cp", dir.toString(), mainClass, redefClassPath);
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
        Path dir = Files.createTempDirectory("jvmti-redefine");
        try {
            Path agentSo = buildAgent(dir, "jvmtiredefine");

            // Version A is the running class (on the classpath); version B is
            // compiled to a separate directory to serve as redefinition bytes.
            compileTo(dir, "RedefProbe", PROBE_SRC_A);
            Path redefDir = dir.resolve("redef");
            compileTo(redefDir, "RedefProbe", PROBE_SRC_B);
            Path redefClass = redefDir.resolve("RedefProbe.class");

            Path outFile = dir.resolve("agent.out");
            String output = launchChild(dir, agentSo, outFile, "RedefProbe",
                    redefClass.toString());
            check(output.contains("before=111"), "probe reports value()=111 before redefinition");
            check(output.contains("after=222"),
                    "RedefineClasses changed value() to 222 (got: " + output + ")");
            check(output.contains("done"), "probe completed retransform() and main");

            Map<String, String> props = parse(outFile);
            check("yes".equals(prop(props, "onload")), "Agent_OnLoad invoked");
            check("yes".equals(prop(props, "unload")), "Agent_OnUnload invoked at shutdown");
            check(intProp(props, "addcaps.rc") == 0,
                    "AddCapabilities returns JVMTI_ERROR_NONE (0)");

            check(intProp(props, "redefine.rc") == 0,
                    "RedefineClasses returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "retransform.rc") == 0,
                    "RetransformClasses returns JVMTI_ERROR_NONE (0)");

            check(intProp(props, "hook.initial") >= 1,
                    "ClassFileLoadHook fired for the initial load (class_being_redefined == NULL)");
            check(intProp(props, "hook.redefined") >= 2,
                    "ClassFileLoadHook fired for RedefineClasses and RetransformClasses "
                            + "(class_being_redefined != NULL)");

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
