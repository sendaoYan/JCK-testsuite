/*
 * @test
 * @summary JLS 12.7 (Java SE 27): classes loaded by the bootstrap loader may not be
 *          unloaded; they have a null class loader and remain usable.
 * @run main BootstrapLoaderNotUnloaded
 */

public class BootstrapLoaderNotUnloaded {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // The bootstrap loader is the null class loader.
        check(String.class.getClassLoader() == null, "bootstrap class has null loader");
        check(Integer.class.getClassLoader() == null, "another bootstrap class has null loader");

        // JLS 12.7: classes loaded by the bootstrap loader may not be unloaded.
        // Hold only a weak reference to a bootstrap-loaded Class object, force GC,
        // and confirm it is still reachable (bootstrap classes are never unloaded).
        java.lang.ref.WeakReference<Class<?>> cRef =
                new java.lang.ref.WeakReference<Class<?>>(String.class);
        for (int i = 0; i < 3; i++) {
            System.gc();
            System.runFinalization();
        }
        check(cRef.get() == String.class, "bootstrap-loaded Class not unloaded by GC");
        check("abc".equals(String.valueOf(new char[] { 'a', 'b', 'c' })), "bootstrap-loaded class still usable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
