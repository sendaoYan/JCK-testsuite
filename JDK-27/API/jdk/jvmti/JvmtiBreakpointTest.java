/*
 * @test
 * @requires os.family == "linux"
 * @summary JVMTI breakpoint / single-step / local-variable contract: build a
 *          native agent from embedded C with gcc (or load the prebuilt
 *          libjvmtibreakpoint.so via -nativepath), launch a child JVM with
 *          -agentpath, set a breakpoint at a known method entry, and assert the
 *          Breakpoint event, GetLocalInt/SetLocalInt rewriting the parameter
 *          (observable in the method's return), ClearBreakpoint, and a SingleStep
 *          event.
 * @library /lib
 * @modules jdk.compiler
 * @run main/othervm JvmtiBreakpointTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JvmtiBreakpointTest {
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
    // Embedded C agent (identical to jvmtibreakpoint.c in this directory)
    // ------------------------------------------------------------------
    static final String AGENT_SRC =
        "/*\n" +
        " * JVMTI agent: breakpoint, single-step and local-variable read/write\n" +
        " * observations.\n" +
        " *\n" +
        " * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe\n" +
        " * class BreakProbe declares a native method install() implemented here; it\n" +
        " * sets a breakpoint at the entry of BreakProbe.target(int).  When the\n" +
        " * breakpoint is hit the agent records (every key is emitted exactly once):\n" +
        " *\n" +
        " *   onload=yes                    Agent_OnLoad entered and returned JNI_OK\n" +
        " *   addcaps.rc=<jvmtiError>       AddCapabilities return code (expect NONE=0)\n" +
        " *   setbp.rc=<jvmtiError>         SetBreakpoint(target, 0) return code\n" +
        " *   breakpoint=yes                the Breakpoint event fired for target()\n" +
        " *   local.read.rc=<jvmtiError>    GetLocalInt(thread, depth=0, slot=0) return code\n" +
        " *   local.read.value=<jint>       the parameter x read at the breakpoint (expect 41)\n" +
        " *   local.write.rc=<jvmtiError>   SetLocalInt(thread, 0, 0, 42) return code\n" +
        " *   local.after.value=<jint>      GetLocalInt after the write (expect 42)\n" +
        " *   clearbp.rc=<jvmtiError>       ClearBreakpoint(target, 0) return code\n" +
        " *   step.enable.rc=<jvmtiError>   SetEventNotificationMode(ENABLE, SINGLE_STEP, thread)\n" +
        " *   singlestep=yes                the SingleStep event fired\n" +
        " *   step.disable.rc=<jvmtiError>  SetEventNotificationMode(DISABLE, SINGLE_STEP, thread)\n" +
        " *   unload=yes                    Agent_OnUnload entered at VM shutdown\n" +
        " *\n" +
        " * target(int) is static, so its parameter occupies local-variable slot 0.  The\n" +
        " * breakpoint suspends the thread, making GetLocalInt/SetLocalInt legal inside\n" +
        " * the Breakpoint callback; SetLocalInt rewrites x to 42 so that target()\n" +
        " * returns 43, which the probe prints as result=43.\n" +
        " *\n" +
        " * Compiled at run time against the JDK under test's own jvmti.h; see\n" +
        " * JvmtiBreakpointTest.java for the Java side.\n" +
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
        "static void JNICALL onBreakpoint(jvmtiEnv* jvmti, JNIEnv* env,\n" +
        "                                 jthread thread, jmethodID method, jlocation location) {\n" +
        "    jint value = 0;\n" +
        "    jint rc;\n" +
        "    (void)env;\n" +
        "\n" +
        "    emit(\"breakpoint\", \"yes\");\n" +
        "\n" +
        "    rc = (*jvmti)->GetLocalInt(jvmti, thread, 0, 0, &value);\n" +
        "    emitint(\"local.read.rc\", rc);\n" +
        "    emitint(\"local.read.value\", value);\n" +
        "\n" +
        "    rc = (*jvmti)->SetLocalInt(jvmti, thread, 0, 0, 42);\n" +
        "    emitint(\"local.write.rc\", rc);\n" +
        "\n" +
        "    value = 0;\n" +
        "    if ((*jvmti)->GetLocalInt(jvmti, thread, 0, 0, &value) == JVMTI_ERROR_NONE)\n" +
        "        emitint(\"local.after.value\", value);\n" +
        "\n" +
        "    rc = (*jvmti)->ClearBreakpoint(jvmti, method, location);\n" +
        "    emitint(\"clearbp.rc\", rc);\n" +
        "\n" +
        "    rc = (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,\n" +
        "                                            JVMTI_EVENT_SINGLE_STEP, thread);\n" +
        "    emitint(\"step.enable.rc\", rc);\n" +
        "}\n" +
        "\n" +
        "static void JNICALL onSingleStep(jvmtiEnv* jvmti, JNIEnv* env,\n" +
        "                                 jthread thread, jmethodID method, jlocation location) {\n" +
        "    jint rc;\n" +
        "    (void)env; (void)method; (void)location;\n" +
        "\n" +
        "    emit(\"singlestep\", \"yes\");\n" +
        "    rc = (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_DISABLE,\n" +
        "                                            JVMTI_EVENT_SINGLE_STEP, thread);\n" +
        "    emitint(\"step.disable.rc\", rc);\n" +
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
        "    caps.can_generate_breakpoint_events = 1;\n" +
        "    caps.can_generate_single_step_events = 1;\n" +
        "    caps.can_access_local_variables = 1;\n" +
        "    rc = (*jvmti)->AddCapabilities(jvmti, &caps);\n" +
        "    emitint(\"addcaps.rc\", rc);\n" +
        "\n" +
        "    memset(&callbacks, 0, sizeof callbacks);\n" +
        "    callbacks.Breakpoint = onBreakpoint;\n" +
        "    callbacks.SingleStep = onSingleStep;\n" +
        "    (*jvmti)->SetEventCallbacks(jvmti, &callbacks, sizeof callbacks);\n" +
        "    (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,\n" +
        "                                       JVMTI_EVENT_BREAKPOINT, NULL);\n" +
        "\n" +
        "    return JNI_OK;\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {\n" +
        "    (void)vm;\n" +
        "    emit(\"unload\", \"yes\");\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT void JNICALL Java_BreakProbe_install(JNIEnv* env, jclass klass) {\n" +
        "    jvmtiEnv* jvmti = g_jvmti;\n" +
        "    jmethodID mid;\n" +
        "    jint rc;\n" +
        "\n" +
        "    if (jvmti == NULL) return;\n" +
        "    mid = (*env)->GetStaticMethodID(env, klass, \"target\", \"(I)I\");\n" +
        "    if (mid == NULL)\n" +
        "        return;\n" +
        "    rc = (*jvmti)->SetBreakpoint(jvmti, mid, 0);\n" +
        "    emitint(\"setbp.rc\", rc);\n" +
        "}\n";

    static final String PROBE_SRC =
        "public class BreakProbe {\n" +
        "    static native void install();\n" +
        "    static int target(int x) { return x + 1; }\n" +
        "    public static void main(String[] args) {\n" +
        "        install();\n" +
        "        int r = target(41);\n" +
        "        System.out.println(\"result=\" + r);\n" +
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
        Path dir = Files.createTempDirectory("jvmti-breakpoint");
        try {
            Path agentSo = buildAgent(dir, "jvmtibreakpoint");
            compileProbe(dir, "BreakProbe", PROBE_SRC);

            Path outFile = dir.resolve("agent.out");
            String output = launchChild(dir, agentSo, outFile, "BreakProbe");
            check(output.contains("probe-ok"), "debuggee main executed to completion");
            check(output.contains("result=43"),
                    "SetLocalInt rewrote the parameter so target() returns 43 (got: " + output + ")");

            Map<String, String> props = parse(outFile);
            check("yes".equals(prop(props, "onload")), "Agent_OnLoad invoked");
            check("yes".equals(prop(props, "unload")), "Agent_OnUnload invoked at shutdown");
            check(intProp(props, "addcaps.rc") == 0,
                    "AddCapabilities returns JVMTI_ERROR_NONE (0)");

            check(intProp(props, "setbp.rc") == 0,
                    "SetBreakpoint(target, 0) returns JVMTI_ERROR_NONE (0)");
            check("yes".equals(prop(props, "breakpoint")),
                    "Breakpoint event fired for target()");
            check(intProp(props, "local.read.rc") == 0,
                    "GetLocalInt returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "local.read.value") == 41,
                    "GetLocalInt reads the parameter x = 41");
            check(intProp(props, "local.write.rc") == 0,
                    "SetLocalInt returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "local.after.value") == 42,
                    "GetLocalInt after SetLocalInt reads 42");
            check(intProp(props, "clearbp.rc") == 0,
                    "ClearBreakpoint returns JVMTI_ERROR_NONE (0)");
            check(intProp(props, "step.enable.rc") == 0,
                    "SetEventNotificationMode(ENABLE, SINGLE_STEP) returns JVMTI_ERROR_NONE (0)");
            check("yes".equals(prop(props, "singlestep")),
                    "SingleStep event fired");
            check(intProp(props, "step.disable.rc") == 0,
                    "SetEventNotificationMode(DISABLE, SINGLE_STEP) returns JVMTI_ERROR_NONE (0)");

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
