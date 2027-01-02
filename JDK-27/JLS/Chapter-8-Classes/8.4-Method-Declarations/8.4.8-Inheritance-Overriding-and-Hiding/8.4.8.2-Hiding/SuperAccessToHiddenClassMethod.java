/*
 * @test
 * @summary JLS 8.4.8.2: a hidden class method can be accessed by a method
 *          invocation containing the keyword super. Note: super is prohibited
 *          in a static context (8.4.3.2), so the super invocation appears in an
 *          instance method of the subclass.
 * @run main SuperAccessToHiddenClassMethod
 */

class A {
    static String g() { return "A"; }
}

class B extends A {
    static String g() { return "B"; }
    String viaSuper() { return super.g() + "B"; }
}

public class SuperAccessToHiddenClassMethod {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        check(B.g().equals("B"), "qualified name accesses hiding method");
        check(A.g().equals("A"), "qualified name accesses hidden method");
        check(new B().viaSuper().equals("AB"),
              "super.g() accesses hidden class method A.g");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
