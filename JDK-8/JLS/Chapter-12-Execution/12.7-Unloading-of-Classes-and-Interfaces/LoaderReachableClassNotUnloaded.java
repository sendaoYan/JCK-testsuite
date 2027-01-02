/*
 * @test
 * @summary JLS 12.7 (Java SE 8): a class or interface may be unloaded if and only if
 *          its defining class loader may be reclaimed by the garbage collector; while
 *          the defining loader is still strongly reachable its classes are not
 *          unloaded, repeated loadClass returns the same Class object, and static
 *          state is preserved.
 * @library /lib
 * @compile LoaderReachableClassNotUnloaded.java Probe.java
 * @run main LoaderReachableClassNotUnloaded
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;

public class LoaderReachableClassNotUnloaded {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        byte[] bytes = probeBytes();

        // Control: once the defining loader is unreachable, both the loader and its
        // class can be reclaimed/unloaded.
        WeakReference<?>[] control = defineUnreachable(bytes);
        boolean reclaimed = false;
        for (int i = 0; i < 50 && !reclaimed; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
            reclaimed = allCleared(control);
        }
        if (!reclaimed) {
            throw new jtreg.SkippedException(
                    "unreachable class loader not reclaimed within bounded GC loop");
        }
        check(control[0].get() == null, "control class unloaded after its loader became unreachable");

        // While the defining loader is strongly reachable, its class must not be
        // unloaded even though only a weak reference to the Class remains.
        TestLoader loader = new TestLoader(bytes);
        Class<?> c = loader.loadClass("Probe");
        check(c.getClassLoader() == loader, "class defined by the custom loader");
        keepAlive = loader;
        WeakReference<Class<?>> classRef = new WeakReference<Class<?>>(c);
        WeakReference<TestLoader> loaderRef = new WeakReference<TestLoader>(loader);
        c = null;
        loader = null;
        for (int i = 0; i < 10; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(10);
        }
        check(loaderRef.get() != null, "strongly referenced loader is still reachable");
        check(classRef.get() != null, "class not unloaded while its defining loader is reachable");
        check(classRef.get().getClassLoader() == loaderRef.get(), "class still defined by its loader");

        // Repeated loadClass returns the same Class object and preserves static state.
        TestLoader reachable = (TestLoader) keepAlive;
        Class<?> first = reachable.loadClass("Probe");
        Class<?> second = reachable.loadClass("Probe");
        check(first == second, "repeated loadClass returns the same Class object");
        java.lang.reflect.Field counter = first.getDeclaredField("counter");
        counter.setAccessible(true);
        counter.setInt(null, 41);
        Class<?> third = reachable.loadClass("Probe");
        check(third == first, "loadClass after GC returns the same Class object");
        check(counter.getInt(null) == 41, "static state preserved while loader is reachable");
        System.out.println("PASS (" + passed + " assertions)");
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
    static String javapBin() { return jdkHome() + "/bin/javap"; }
    static void write(Path d, String name, String content) throws IOException {
        Path p = d.resolve(name);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes("UTF-8"));
    }
    static void javac(Path d, String... files) throws Exception {
        String[] c = new String[files.length + 5];
        c[0] = javacBin(); c[1] = "-cp"; c[2] = "."; c[3] = "-d"; c[4] = ".";
        System.arraycopy(files, 0, c, 5, files.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static void javacArgs(Path d, String... args) throws Exception {
        String[] c = new String[args.length + 1];
        c[0] = javacBin();
        System.arraycopy(args, 0, c, 1, args.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        // Keep stdout separate from stderr: the launcher writes
        // "Picked up JAVA_TOOL_OPTIONS: ..." (and other JVM notices) to
        // stderr, which would otherwise satisfy loose contains("1"/"2"/"5")
        // assertions and make them tautological. Assert on stdout only, and
        // drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so child behaviour is the same
        // on every host regardless of the caller's environment.
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        // Drain stdout and stderr concurrently so neither pipe can fill up and
        // deadlock the child; then wait with a hard bound and kill on timeout.
        final java.io.InputStream outIn = p.getInputStream();
        final java.io.InputStream errIn = p.getErrorStream();
        final StringBuilder outBuf = new StringBuilder();
        final StringBuilder errBuf = new StringBuilder();
        Thread outT = new Thread(new Runnable() {
            public void run() {
                try { outBuf.append(readAll(outIn)); } catch (IOException ignore) { }
            }
        });
        Thread errT = new Thread(new Runnable() {
            public void run() {
                try { errBuf.append(readAll(errIn)); } catch (IOException ignore) { }
            }
        });
        outT.start();
        errT.start();
        boolean finished = p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 30s: "
                    + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        String out = outBuf.toString();
        String err = errBuf.toString();
        int exit = p.exitValue();
        return exit == 0 ? "exit=" + exit + "\n" + out
                         : "exit=" + exit + "\n" + out + "\n" + err;
    }
    static String readAll(java.io.InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }


    // Strong reference kept across the GC loop below.
    static Object keepAlive;

    static class TestLoader extends ClassLoader {
        private final byte[] bytes;
        TestLoader(byte[] bytes) {
            super(null);
            this.bytes = bytes;
        }
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if ("Probe".equals(name)) {
                return defineClass("Probe", bytes, 0, bytes.length);
            }
            throw new ClassNotFoundException(name);
        }
    }

    static byte[] probeBytes() throws Exception {
        InputStream in = LoaderReachableClassNotUnloaded.class
                .getResourceAsStream("Probe.class");
        if (in == null) throw new AssertionError("Probe.class resource not found");
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    static WeakReference<?>[] defineUnreachable(byte[] bytes) throws Exception {
        TestLoader loader = new TestLoader(bytes);
        Class<?> c = loader.loadClass("Probe");
        return new WeakReference<?>[] {
                new WeakReference<Class<?>>(c),
                new WeakReference<TestLoader>(loader)
        };
    }

    static boolean allCleared(WeakReference<?>[] refs) {
        for (WeakReference<?> r : refs) {
            if (r.get() != null) return false;
        }
        return true;
    }
}
