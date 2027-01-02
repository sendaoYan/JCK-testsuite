/*
 * @test
 * @requires os.family == "linux"
 * @summary JNI Invocation API contract: build a native launcher from embedded C
 *          with gcc, and assert JNI_CreateJavaVM, GetVersion,
 *          JNI_GetCreatedJavaVMs, AttachCurrentThread, DetachCurrentThread and
 *          DestroyJavaVM against a real JVM created and destroyed in-process.
 * @library /lib
 * @run main/othervm JniInvocationTest
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Conformance test for the JNI Invocation API (JNI spec chapter 5).  Unlike the
 * other tests in this directory, which load a shared library via System.load,
 * the Invocation API is exercised by a standalone C launcher: the C source is
 * embedded below, written to the scratch dir, compiled with gcc against the JDK
 * under test's own jni.h and linked against its libjvm.so, then executed.  The
 * launcher creates a real JVM in-process, records key=value observations for
 * every Invocation API call, and returns 0; all assertions live here on the
 * Java side.  The launcher is an executable rather than a System.load-able
 * library, so it is not part of the `make native` shared-library build (which
 * compiles every *.c as a shared object) and always self-compiles at run time.
 */
public class JniInvocationTest {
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
    // Embedded launcher C source (JNI Invocation API).
    //
    // Creates a JVM with JNI_CreateJavaVM, records GetVersion / FindClass /
    // JNI_GetCreatedJavaVMs, attaches a fresh native thread to exercise
    // AttachCurrentThread / DetachCurrentThread, then DestroyJavaVM.
    // Every observation is printed as key=value (one per line) to stdout.
    // ------------------------------------------------------------------
    static final String LAUNCHER_SRC =
        "/*\n" +
        " * JNI Invocation API launcher (canonical source embedded in\n" +
        " * JniInvocationTest.java).  Built as an executable against the JDK under\n" +
        " * test's own jni.h and libjvm.so, not as a shared library:\n" +
        " *\n" +
        " *   gcc -Wall -Wextra -pthread -I<jdk>/include -I<jdk>/include/linux \\\n" +
        " *       -L<jdk>/lib/server -Wl,-rpath,<jdk>/lib/server \\\n" +
        " *       -o jniinvocation jniinvocation.c -ljvm\n" +
        " *\n" +
        " * Observations written to stdout as key=value lines (one per call):\n" +
        " *\n" +
        " *   create.rc=<jint>             JNI_CreateJavaVM return code (expect JNI_OK=0)\n" +
        " *   create.vm.nonnull=<0|1>      whether a non-NULL JavaVM* was returned\n" +
        " *   create.env.nonnull=<0|1>     whether a non-NULL JNIEnv* was returned\n" +
        " *   version=<jint>               GetVersion result (expect >= JNI_VERSION_1_6)\n" +
        " *   env.usable=<0|1>             FindClass(\"java/lang/String\") via the created env\n" +
        " *   createdvms.null.rc=<jint>    JNI_GetCreatedJavaVMs(NULL,0,&count) return code\n" +
        " *   createdvms.count=<jint>      number of created VMs reported\n" +
        " *   createdvms.buf.rc=<jint>     JNI_GetCreatedJavaVMs(buf,n,&got) return code\n" +
        " *   createdvms.buf.n=<jint>      VMs written into the buffer\n" +
        " *   createdvms.includes.self=<0|1>  whether the created VM is in the buffer\n" +
        " *   attach.rc=<jint>             AttachCurrentThread return code on a new thread\n" +
        " *   attach.env.nonnull=<0|1>     non-NULL JNIEnv* from AttachCurrentThread\n" +
        " *   attach.env.usable=<0|1>      FindClass via the attached thread's env\n" +
        " *   detach.rc=<jint>             DetachCurrentThread return code\n" +
        " *   destroy.rc=<jint>            DestroyJavaVM return code (expect JNI_OK=0)\n" +
        " */\n" +
        "#include <jni.h>\n" +
        "#include <pthread.h>\n" +
        "#include <stdio.h>\n" +
        "\n" +
        "static JavaVM* g_vm;\n" +
        "\n" +
        "static void emit(const char* key, long value) {\n" +
        "    printf(\"%s=%ld\\n\", key, value);\n" +
        "    fflush(stdout);\n" +
        "}\n" +
        "\n" +
        "typedef struct {\n" +
        "    jint attach_rc;\n" +
        "    int env_nonnull;\n" +
        "    int env_usable;\n" +
        "    jint detach_rc;\n" +
        "} attach_result_t;\n" +
        "\n" +
        "static void* attach_thread(void* arg) {\n" +
        "    attach_result_t* r = (attach_result_t*)arg;\n" +
        "    JNIEnv* env = NULL;\n" +
        "    r->attach_rc = (*g_vm)->AttachCurrentThread(g_vm, (void**)&env, NULL);\n" +
        "    r->env_nonnull = (env != NULL) ? 1 : 0;\n" +
        "    r->env_usable = 0;\n" +
        "    if (env != NULL) {\n" +
        "        jclass s = (*env)->FindClass(env, \"java/lang/String\");\n" +
        "        r->env_usable = (s != NULL) ? 1 : 0;\n" +
        "    }\n" +
        "    r->detach_rc = (*g_vm)->DetachCurrentThread(g_vm);\n" +
        "    return NULL;\n" +
        "}\n" +
        "\n" +
        "int main(int argc, char** argv) {\n" +
        "    JavaVM* vm = NULL;\n" +
        "    JNIEnv* env = NULL;\n" +
        "    JavaVMOption option;\n" +
        "    JavaVMInitArgs args;\n" +
        "    jint rc;\n" +
        "    (void)argc; (void)argv;\n" +
        "\n" +
        "    option.optionString = (char*)\"-Djava.class.path=.\";\n" +
        "    args.version = JNI_VERSION_1_8;\n" +
        "    args.nOptions = 1;\n" +
        "    args.options = &option;\n" +
        "    args.ignoreUnrecognized = JNI_FALSE;\n" +
        "\n" +
        "    rc = JNI_CreateJavaVM(&vm, (void**)&env, &args);\n" +
        "    emit(\"create.rc\", rc);\n" +
        "    emit(\"create.vm.nonnull\", vm != NULL ? 1 : 0);\n" +
        "    emit(\"create.env.nonnull\", env != NULL ? 1 : 0);\n" +
        "\n" +
        "    if (env != NULL) {\n" +
        "        jint ver = (*env)->GetVersion(env);\n" +
        "        jclass s = (*env)->FindClass(env, \"java/lang/String\");\n" +
        "        emit(\"version\", ver);\n" +
        "        emit(\"env.usable\", s != NULL ? 1 : 0);\n" +
        "    } else {\n" +
        "        emit(\"version\", -1);\n" +
        "        emit(\"env.usable\", 0);\n" +
        "    }\n" +
        "\n" +
        "    if (vm != NULL) {\n" +
        "        jsize count = 0;\n" +
        "        jsize n = 0;\n" +
        "        JavaVM* vms[8];\n" +
        "        jsize i;\n" +
        "        int found = 0;\n" +
        "\n" +
        "        rc = JNI_GetCreatedJavaVMs(NULL, 0, &count);\n" +
        "        emit(\"createdvms.null.rc\", rc);\n" +
        "        emit(\"createdvms.count\", count);\n" +
        "\n" +
        "        rc = JNI_GetCreatedJavaVMs(vms, (jsize)(sizeof vms / sizeof vms[0]), &n);\n" +
        "        emit(\"createdvms.buf.rc\", rc);\n" +
        "        emit(\"createdvms.buf.n\", n);\n" +
        "\n" +
        "        for (i = 0; i < n; i++) {\n" +
        "            if (vms[i] == vm) found = 1;\n" +
        "        }\n" +
        "        emit(\"createdvms.includes.self\", found);\n" +
        "\n" +
        "        g_vm = vm;\n" +
        "        {\n" +
        "            pthread_t th;\n" +
        "            attach_result_t r;\n" +
        "            int prc = pthread_create(&th, NULL, attach_thread, &r);\n" +
        "            if (prc == 0) {\n" +
        "                pthread_join(th, NULL);\n" +
        "                emit(\"attach.rc\", r.attach_rc);\n" +
        "                emit(\"attach.env.nonnull\", r.env_nonnull);\n" +
        "                emit(\"attach.env.usable\", r.env_usable);\n" +
        "                emit(\"detach.rc\", r.detach_rc);\n" +
        "            } else {\n" +
        "                emit(\"attach.rc\", -1);\n" +
        "                emit(\"attach.env.nonnull\", 0);\n" +
        "                emit(\"attach.env.usable\", 0);\n" +
        "                emit(\"detach.rc\", -1);\n" +
        "            }\n" +
        "        }\n" +
        "\n" +
        "        rc = (*vm)->DestroyJavaVM(vm);\n" +
        "        emit(\"destroy.rc\", rc);\n" +
        "    } else {\n" +
        "        emit(\"createdvms.null.rc\", -1);\n" +
        "        emit(\"createdvms.count\", -1);\n" +
        "        emit(\"createdvms.buf.rc\", -1);\n" +
        "        emit(\"createdvms.buf.n\", -1);\n" +
        "        emit(\"createdvms.includes.self\", 0);\n" +
        "        emit(\"attach.rc\", -1);\n" +
        "        emit(\"attach.env.nonnull\", 0);\n" +
        "        emit(\"attach.env.usable\", 0);\n" +
        "        emit(\"detach.rc\", -1);\n" +
        "        emit(\"destroy.rc\", -1);\n" +
        "    }\n" +
        "\n" +
        "    printf(\"PASS\\n\");\n" +
        "    fflush(stdout);\n" +
        "    return 0;\n" +
        "}\n";

    // ------------------------------------------------------------------
    // Build / launch helpers
    // ------------------------------------------------------------------
    static Path jdkHome() {
        Path p = Paths.get(System.getProperty("java.home"));
        return p.endsWith("jre") ? p.getParent() : p;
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
            throw new AssertionError("process failed rc=" + p.exitValue()
                    + " output: " + out);
        return out;
    }

    static String prop(Map<String, String> m, String k) {
        return m.getOrDefault(k, "");
    }

    static int intProp(Map<String, String> m, String k) {
        try { return Integer.parseInt(m.get(k)); } catch (Exception e) { return -1; }
    }

    static Map<String, String> parse(String output) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String line : output.split("\\R")) {
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            m.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        return m;
    }

    // ------------------------------------------------------------------
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jni-invocation");
        try {
            if (!gccAvailable())
                throw new jtreg.SkippedException("no C compiler (gcc) available; launcher cannot be built");

            Path cFile = dir.resolve("jniinvocation.c");
            Path launcher = dir.resolve("jniinvocation");
            Files.write(cFile, LAUNCHER_SRC.getBytes("UTF-8"));

            Path inc = jdkHome().resolve("include");
            Path server = jdkHome().resolve("lib").resolve("server");
            runCollect(new ProcessBuilder("gcc", "-Wall", "-Wextra", "-pthread",
                    "-I" + inc, "-I" + inc.resolve("linux"),
                    "-L" + server, "-Wl,-rpath," + server,
                    "-o", launcher.toString(), cFile.toString(), "-ljvm"));

            String output = runCollect(new ProcessBuilder(launcher.toString()));

            Map<String, String> props = parse(output);
            check(intProp(props, "create.rc") == 0,
                    "JNI_CreateJavaVM returns JNI_OK (0)");
            check(intProp(props, "create.vm.nonnull") == 1,
                    "JNI_CreateJavaVM returns a non-NULL JavaVM*");
            check(intProp(props, "create.env.nonnull") == 1,
                    "JNI_CreateJavaVM returns a non-NULL JNIEnv*");

            int version = intProp(props, "version");
            check(version >= 0x00010006,
                    "GetVersion returns a JNI version >= JNI_VERSION_1_6 (got 0x"
                            + Integer.toHexString(version) + ")");
            check(intProp(props, "env.usable") == 1,
                    "JNIEnv from JNI_CreateJavaVM is usable (FindClass java/lang/String)");

            check(intProp(props, "createdvms.null.rc") == 0,
                    "JNI_GetCreatedJavaVMs(NULL,0) returns JNI_OK (0)");
            check(intProp(props, "createdvms.count") >= 1,
                    "JNI_GetCreatedJavaVMs reports at least one created VM");
            check(intProp(props, "createdvms.buf.rc") == 0,
                    "JNI_GetCreatedJavaVMs(buffer) returns JNI_OK (0)");
            check(intProp(props, "createdvms.buf.n") == intProp(props, "createdvms.count"),
                    "JNI_GetCreatedJavaVMs fills the buffer with the reported count");
            check(intProp(props, "createdvms.includes.self") == 1,
                    "JNI_GetCreatedJavaVMs includes the VM created by JNI_CreateJavaVM");

            check(intProp(props, "attach.rc") == 0,
                    "AttachCurrentThread returns JNI_OK (0) on a new native thread");
            check(intProp(props, "attach.env.nonnull") == 1,
                    "AttachCurrentThread yields a non-NULL JNIEnv*");
            check(intProp(props, "attach.env.usable") == 1,
                    "JNIEnv from AttachCurrentThread is usable (FindClass java/lang/String)");
            check(intProp(props, "detach.rc") == 0,
                    "DetachCurrentThread returns JNI_OK (0)");

            check(intProp(props, "destroy.rc") == 0,
                    "DestroyJavaVM returns JNI_OK (0)");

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
