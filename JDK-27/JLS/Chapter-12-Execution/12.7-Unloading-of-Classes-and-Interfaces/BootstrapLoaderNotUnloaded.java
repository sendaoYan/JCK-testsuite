/*
 * @test
 * @summary JLS 12.7 (Java SE 27): a class or interface may be unloaded if and
 *          only if its defining class loader can be reclaimed by the garbage
 *          collector, and classes loaded by the bootstrap loader (which is never
 *          reclaimed) may not be unloaded. Separately, the Class API reports the
 *          bootstrap loader as null, and bootstrap-loaded classes remain usable.
 * @library /lib
 * @run main BootstrapLoaderNotUnloaded
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;

public class BootstrapLoaderNotUnloaded {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // A dependency-free class whose bytes are re-defined by a custom loader.
    static class Probe { }

    static class TestLoader extends ClassLoader {
        Class<?> define(byte[] bytes) {
            return defineClass(null, bytes, 0, bytes.length);
        }
    }

    static byte[] probeBytes() throws Exception {
        InputStream in = BootstrapLoaderNotUnloaded.class
                .getResourceAsStream("BootstrapLoaderNotUnloaded$Probe.class");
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

    // Defines Probe with a fresh custom loader and returns only weak references
    // to the defined Class object and to its loader, so both become unreachable.
    static WeakReference<?>[] defineUnreachableClass() throws Exception {
        byte[] bytes = probeBytes();
        TestLoader loader = new TestLoader();
        Class<?> c = loader.define(bytes);
        if (c.getClassLoader() != loader)
            throw new AssertionError("custom-loaded class must report its defining loader");
        if (c.getClassLoader() == null)
            throw new AssertionError("custom-loaded class must not have null loader");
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

    public static void main(String[] args) throws Exception {
        // JLS 12.7 positive control: a class defined by an otherwise unreachable
        // custom class loader can be reclaimed/unloaded once no strong reference
        // remains. Bounded retry: reclamation timing is not mandated and
        // -XX:+DisableExplicitGC can turn System.gc() into a no-op.
        WeakReference<?>[] customRefs = defineUnreachableClass();
        boolean reclaimed = false;
        for (int i = 0; i < 50 && !reclaimed; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(20);
            reclaimed = allCleared(customRefs);
        }
        if (!reclaimed) {
            throw new jtreg.SkippedException(
                    "custom class loader not reclaimed within bounded GC loop");
        }
        check(customRefs[0].get() == null, "custom-loaded Class unloaded after GC");
        check(customRefs[1].get() == null, "custom class loader reclaimed after GC");

        // Control passed: GC demonstrably reclaims unreachable loaders/classes.
        // Now hold only a weak reference to a bootstrap-loaded Class object,
        // force GC again, and confirm it is still reachable: the bootstrap loader
        // is never reclaimed, so its classes may not be unloaded (JLS 12.7).
        WeakReference<Class<?>> bootstrapRef = new WeakReference<Class<?>>(String.class);
        for (int i = 0; i < 3; i++) {
            System.gc();
            System.runFinalization();
        }
        check(bootstrapRef.get() == String.class,
                "bootstrap-loaded Class not unloaded by GC");

        // Class API contract (distinct from the JLS 12.7 unloading rule):
        // the bootstrap loader is represented as null by Class.getClassLoader().
        check(String.class.getClassLoader() == null, "bootstrap class has null loader");
        check(Integer.class.getClassLoader() == null, "another bootstrap class has null loader");
        check("abc".equals(String.valueOf(new char[] { 'a', 'b', 'c' })),
                "bootstrap-loaded class still usable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
