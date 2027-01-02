/*
 * @test
 * @summary JLS 12.7: a class may be unloaded if and only if its defining class
 *          loader may be reclaimed by the garbage collector; while the defining
 *          loader is still strongly reachable, its classes are not unloaded.
 * @library /lib
 * @run main LoaderReachableClassNotUnloaded
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;

public class LoaderReachableClassNotUnloaded {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Probe { }

    static class TestLoader extends ClassLoader {
        Class<?> define(byte[] bytes) {
            return defineClass(null, bytes, 0, bytes.length);
        }
    }

    // Strong reference kept across the GC loop below.
    static Object keepAlive;

    static byte[] probeBytes() throws Exception {
        InputStream in = LoaderReachableClassNotUnloaded.class
                .getResourceAsStream("LoaderReachableClassNotUnloaded$Probe.class");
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

    static WeakReference<?>[] defineUnreachable(byte[] bytes) {
        TestLoader loader = new TestLoader();
        Class<?> c = loader.define(bytes);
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

    @SuppressWarnings("removal")
    public static void main(String[] args) throws Exception {
        byte[] bytes = probeBytes();

        // Control: once the defining loader is unreachable, both the loader and
        // its class can be reclaimed/unloaded.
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

        // While the defining loader is strongly reachable, its class must not
        // be unloaded even though only a weak reference to the Class remains.
        TestLoader loader = new TestLoader();
        Class<?> c = loader.define(bytes);
        check(c.getClassLoader() == loader, "class defined by the custom loader");
        keepAlive = loader;
        WeakReference<Class<?>> classRef = new WeakReference<>(c);
        WeakReference<TestLoader> loaderRef = new WeakReference<>(loader);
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

        System.out.println("PASS (" + passed + " assertions)");
    }
}
