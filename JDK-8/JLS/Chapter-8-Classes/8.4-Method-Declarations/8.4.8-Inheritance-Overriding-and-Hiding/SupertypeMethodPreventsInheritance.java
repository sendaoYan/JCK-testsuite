/*
 * @test
 * @summary JLS 8.4.8 (Java SE 8): a class does not inherit an abstract or
 *          default method if another method m' from another direct supertype
 *          already overrides its declaration. Thus Top.name is not inherited
 *          through Right because Left.name overrides it, and a concrete
 *          superclass method prevents inheritance of a default method.
 * @run main SupertypeMethodPreventsInheritance
 */
interface Top {
    default String name() { return "Top"; }
}
interface Left extends Top {
    default String name() { return "Left"; }
}
interface Right extends Top { }
class Bottom implements Left, Right { }

class B {
    public String f() { return "B"; }
}
interface A {
    default String f() { return "A"; }
}
class C extends B implements A { }

public class SupertypeMethodPreventsInheritance {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        check(new Bottom().name().equals("Left"),
              "Bottom inherits Left.name, not Top.name via Right");
        Right r = new Bottom();
        check(r.name().equals("Left"),
              "invocation through Right dispatches to Left.name");
        check(new C().f().equals("B"),
              "concrete superclass method prevents inheritance of default method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
