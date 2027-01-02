/*
 * @test
 * @requires os.family == "linux"
 * @summary JVMTI dynamic attach contract: build a native agent from embedded C
 *          with gcc (or load the prebuilt libjvmtiattach.so via -nativepath),
 *          load it into a child JVM with com.sun.tools.attach.loadAgentPath, and
 *          assert Agent_OnAttach runs in the live phase with a usable jvmtiEnv
 *          (GetVersionNumber, GetPhase, GetCurrentThread).
 * @library /lib
 * @modules jdk.compiler
 * @modules jdk.attach
 * @run main/othervm JvmtiAttachTest
 */

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JvmtiAttachTest {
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
    // Embedded C agent (identical to jvmtiattach.c in this directory)
    // ------------------------------------------------------------------
    static final String AGENT_SRC =
        "/*\n" +
        " * JVMTI agent: dynamic attach (Agent_OnAttach) observations.\n" +
        " *\n" +
        " * Loaded into a running JVM through com.sun.tools.attach.VirtualMachine.loadAgentPath\n" +
        " * (i.e. -agentlib is NOT used).  The agent exports only Agent_OnAttach; dynamic\n" +
        " * agents run entirely in the live phase, so GetVersionNumber, GetPhase and\n" +
        " * GetCurrentThread are all callable.  Observations are written to <outfile> as\n" +
        " * key=value lines (one per call):\n" +
        " *\n" +
        " *   attach=yes                Agent_OnAttach was entered\n" +
        " *   getenv.rc=<jint>          GetEnv return code (expect JNI_OK=0)\n" +
        " *   version=<jint>            GetVersionNumber (non-zero, kind byte 0x30)\n" +
        " *   phase=<jint>              GetPhase (expect JVMTI_PHASE_LIVE=4)\n" +
        " *   currentthread=yes         GetCurrentThread succeeded (live phase only)\n" +
        " *\n" +
        " * Compiled at run time against the JDK under test's own jvmti.h; see\n" +
        " * JvmtiAttachTest.java for the Java side.  C89/C99-portable, no JVM link\n" +
        " * dependency (jvmti symbols resolve at load time).\n" +
        " */\n" +
        "#include <jvmti.h>\n" +
        "#include <stdio.h>\n" +
        "#include <string.h>\n" +
        "\n" +
        "static char g_outpath[4096];\n" +
        "\n" +
        "static void emit(const char* key, const char* value) {\n" +
        "    FILE* f = fopen(g_outpath, \"a\");\n" +
        "    if (f == NULL) return;\n" +
        "    fprintf(f, \"%s=%s\\n\", key, value);\n" +
        "    fclose(f);\n" +
        "}\n" +
        "\n" +
        "JNIEXPORT jint JNICALL Agent_OnAttach(JavaVM* vm, char* options, void* reserved) {\n" +
        "    jvmtiEnv* jvmti = NULL;\n" +
        "    jvmtiPhase phase = 0;\n" +
        "    jint version = 0;\n" +
        "    jthread current = NULL;\n" +
        "    jint rc;\n" +
        "    char number[64];\n" +
        "    (void)reserved;\n" +
        "\n" +
        "    if (options == NULL || options[0] == '\\0')\n" +
        "        return JNI_ERR;\n" +
        "    strncpy(g_outpath, options, sizeof g_outpath - 1);\n" +
        "    g_outpath[sizeof g_outpath - 1] = '\\0';\n" +
        "\n" +
        "    emit(\"attach\", \"yes\");\n" +
        "\n" +
        "    rc = (*vm)->GetEnv(vm, (void**)&jvmti, JVMTI_VERSION_1_2);\n" +
        "    snprintf(number, sizeof number, \"%d\", (int)rc);\n" +
        "    emit(\"getenv.rc\", number);\n" +
        "    if (rc != JNI_OK)\n" +
        "        return JNI_ERR;\n" +
        "\n" +
        "    if ((*jvmti)->GetVersionNumber(jvmti, &version) == JVMTI_ERROR_NONE) {\n" +
        "        snprintf(number, sizeof number, \"%d\", (int)version);\n" +
        "        emit(\"version\", number);\n" +
        "    }\n" +
        "\n" +
        "    if ((*jvmti)->GetPhase(jvmti, &phase) == JVMTI_ERROR_NONE) {\n" +
        "        snprintf(number, sizeof number, \"%d\", (int)phase);\n" +
        "        emit(\"phase\", number);\n" +
        "    }\n" +
        "\n" +
        "    if ((*jvmti)->GetCurrentThread(jvmti, &current) == JVMTI_ERROR_NONE\n" +
        "            && current != NULL)\n" +
        "        emit(\"currentthread\", \"yes\");\n" +
        "\n" +
        "    return JNI_OK;\n" +
        "}\n";

    static final String TARGET_SRC =
        "public class AttachTarget {\n" +
        "    public static void main(String[] args) throws Exception {\n" +
        "        System.out.println(\"target-ready\");\n" +
        "        System.out.flush();\n" +
        "        java.nio.file.Path stop = java.nio.file.Paths.get(args[0]);\n" +
        "        long deadline = System.currentTimeMillis() + 60000L;\n" +
        "        while (!java.nio.file.Files.exists(stop) && System.currentTimeMillis() < deadline) {\n" +
        "            Thread.sleep(50);\n" +
        "        }\n" +
        "    }\n" +
        "}\n";

    // ------------------------------------------------------------------
    // Build helpers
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
        Path dir = Files.createTempDirectory("jvmti-attach");
        try {
            Path agentSo = buildAgent(dir, "jvmtiattach");

            // Compile a short-lived child target with the JDK under test's javac.
            Path targetFile = dir.resolve("AttachTarget.java");
            Files.write(targetFile, TARGET_SRC.getBytes("UTF-8"));
            runCollect(new ProcessBuilder(javacBinary().toString(),
                    "-d", dir.toString(), targetFile.toString()));

            Path stopFile = dir.resolve("stop");
            Path outFile = dir.resolve("attach.out");
            Files.deleteIfExists(stopFile);
            Files.deleteIfExists(outFile);

            // Launch the child and wait until its main method announces readiness.
            ProcessBuilder child = new ProcessBuilder(javaBinary().toString(),
                    "-cp", dir.toString(), "AttachTarget", stopFile.toString());
            child.redirectErrorStream(true);
            Process p = child.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            boolean ready = false;
            long deadline = System.currentTimeMillis() + 60000L;
            while ((line = reader.readLine()) != null) {
                if ("target-ready".equals(line)) { ready = true; break; }
                if (System.currentTimeMillis() > deadline) break;
            }
            check(ready, "child target reached its main method");

            // Attach to the child (self-attach is not supported by this JDK) and
            // load the native agent; its Agent_OnAttach writes to outFile.
            com.sun.tools.attach.VirtualMachine vm =
                    com.sun.tools.attach.VirtualMachine.attach(String.valueOf(p.pid()));
            try {
                vm.loadAgentPath(agentSo.toString(), outFile.toString());
            } finally {
                vm.detach();
            }

            // Release the child and let it exit cleanly.
            Files.write(stopFile, new byte[0]);
            if (!p.waitFor(60, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new AssertionError("child target did not exit within 60s");
            }
            check(p.exitValue() == 0, "child target exits cleanly (rc=" + p.exitValue() + ")");

            Map<String, String> props = parse(outFile);
            check("yes".equals(prop(props, "attach")), "Agent_OnAttach invoked");
            check(intProp(props, "getenv.rc") == 0,
                    "GetEnv in Agent_OnAttach returns JNI_OK (0)");

            int version = intProp(props, "version");
            check(version > 0, "GetVersionNumber non-zero (got " + version + ")");
            check((version & 0xFF000000) == 0x30000000,
                    "GetVersionNumber JVMTI kind byte 0x30 (got 0x" + Integer.toHexString(version) + ")");

            check(intProp(props, "phase") == 4,
                    "GetPhase in Agent_OnAttach returns JVMTI_PHASE_LIVE (4)");
            check("yes".equals(prop(props, "currentthread")),
                    "GetCurrentThread succeeds in the live phase");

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
