/*
 * @test
 * @summary Class API convention: Class.getClassLoader() reports null for
 *          classes defined by the bootstrap class loader (core platform
 *          classes) and for primitive types.  This is an API proxy check;
 *          JVMS 5.3.1 loading behavior is exercised by
 *          BootstrapClassLoaderLoading.
 * @run main BootstrapClassLoader
 */

public class BootstrapClassLoader {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(Object.class.getClassLoader() == null,
                "Object.getClassLoader() is null (bootstrap loader)");
        check(String.class.getClassLoader() == null,
                "String.getClassLoader() is null (bootstrap loader)");
        check(java.util.List.class.getClassLoader() == null,
                "java.util.List.getClassLoader() is null (bootstrap loader)");
        check(int.class.getClassLoader() == null,
                "primitive Class.getClassLoader() is null per the Class API");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
