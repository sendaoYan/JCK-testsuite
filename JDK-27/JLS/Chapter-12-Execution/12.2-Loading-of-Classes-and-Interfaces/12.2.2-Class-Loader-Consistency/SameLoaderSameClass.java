/*
 * @test
 * @summary JLS 12.2.2: given the same name, a class loader consistently returns
 *          the same Class object.
 * @run main SameLoaderSameClass
 */

public class SameLoaderSameClass {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static class Thing { }

    public static void main(String[] args) throws Exception {
        ClassLoader loader = SameLoaderSameClass.class.getClassLoader();
        check(loader != null, "test class uses a non-bootstrap loader");

        // JLS 12.2.2: a class loader must return the same Class object for a
        // given binary name on every request.
        Class<?> c1 = Class.forName("SameLoaderSameClass$Thing", false, loader);
        Class<?> c2 = Class.forName("SameLoaderSameClass$Thing", false, loader);
        check(c1 == c2, "same loader returns the same Class object");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
