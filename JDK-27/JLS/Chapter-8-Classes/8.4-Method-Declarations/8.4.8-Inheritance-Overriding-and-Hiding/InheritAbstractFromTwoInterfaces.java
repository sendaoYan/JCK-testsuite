/*
 * @test
 * @summary JLS 8.4.8 (Example 8.4.8-1): an abstract class implementing two
 *          unrelated interfaces that both declare an abstract method with the
 *          same signature inherits both abstract methods and compiles; a
 *          concrete class may implement both with one public method.
 * @run main InheritAbstractFromTwoInterfaces
 */

interface I1 { int foo(); }
interface I2 { int foo(); }

abstract class T implements I1, I2 {}

class U implements I1, I2 {
    public int foo() { return 1; }
}

public class InheritAbstractFromTwoInterfaces {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        check(java.lang.reflect.Modifier.isAbstract(T.class.getModifiers()),
              "abstract class inherits both abstract foo methods");
        U u = new U();
        check(((I1) u).foo() == 1 && ((I2) u).foo() == 1,
              "one method implements both abstract methods");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
