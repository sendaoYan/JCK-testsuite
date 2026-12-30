/*
 * @test
 * @summary JVMS 6.5: ldc resolves a CONSTANT_Class entry (emitted for a
 *          reference class literal such as String.class) to the canonical Class
 *          object. Primitive and void class literals (int.class, void.class)
 *          instead compile to getstatic of the wrapper TYPE field, but resolve
 *          to the same canonical Class object.
 * @run main LdcClassConstantTest
 */

public class LdcClassConstantTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // String.class compiles to ldc of a CONSTANT_Class entry.
        check(String.class.getName().equals("java.lang.String"), "ldc String.class name");
        check(String.class == Class.forName("java.lang.String"),
              "ldc Class identical to Class.forName result");

        // Primitive and void class literals compile to getstatic of the wrapper
        // TYPE field (Integer.TYPE / Void.TYPE), not to ldc CONSTANT_Class.
        check(int.class.getName().equals("int"), "int.class name");
        check(void.class.getName().equals("void"), "void.class name");
        check(int[].class.getName().equals("[I"), "int[].class name");
        check(int.class == Integer.TYPE, "int.class is Integer.TYPE");
        check(void.class == Void.TYPE, "void.class is Void.TYPE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
