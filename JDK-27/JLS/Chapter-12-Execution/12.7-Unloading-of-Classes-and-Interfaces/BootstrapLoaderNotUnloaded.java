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
        // Force collection and confirm the Class object remains reachable.
        Class<?> c = String.class;
        for (int i = 0; i < 3; i++) {
            System.gc();
            System.runFinalization();
        }
        check(c == String.class, "bootstrap-loaded Class not unloaded by GC");
        check("abc".equals(String.valueOf(new char[] { 'a', 'b', 'c' })), "bootstrap-loaded class still usable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
