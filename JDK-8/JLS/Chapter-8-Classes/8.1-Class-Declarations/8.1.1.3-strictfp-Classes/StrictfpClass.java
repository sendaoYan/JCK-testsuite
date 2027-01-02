/*
 * @test
 * @summary JLS 8.1.1.3 (Java SE 8): a class may be declared strictfp; all float or
 *          double expressions within the class are FP-strict, which implies that
 *          all methods declared in the class, and all nested types declared in
 *          the class, are implicitly strictfp.
 * @run main StrictfpClass
 */
import java.lang.reflect.Modifier;

public strictfp class StrictfpClass {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    static strictfp double half(double x) { return x / 2.0; }
    static double plain() { return 1.0 / 3.0; }   // implicitly strictfp via class modifier
    static class Nested {
        double d() { return 0.1; }                // implicitly strictfp via enclosing strictfp class
    }
    public static void main(String[] args) throws Exception {
        check(half(10.0) == 5.0, "strictfp class method computes");
        check(Modifier.isStrict(StrictfpClass.class.getDeclaredMethod("half", double.class).getModifiers()),
              "explicit strictfp method has ACC_STRICT");
        check(Modifier.isStrict(StrictfpClass.class.getDeclaredMethod("plain").getModifiers()),
              "method declared in strictfp class is implicitly strictfp");
        check(Modifier.isStrict(Nested.class.getDeclaredMethod("d").getModifiers()),
              "method of nested type declared in strictfp class is implicitly strictfp");
        check(!Modifier.isStrict(NonStrictHelper.class.getDeclaredMethod("d").getModifiers()),
              "method of non-strictfp class lacks ACC_STRICT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}

class NonStrictHelper {
    double d() { return 0.1; }
}
