/*
 * @test
 * @summary JLS 9.4.1: an interface inherits a method from a direct superinterface
 *          only if no other direct superinterface method overrides it; in the
 *          Top/Left/Right/Bottom example, Bottom inherits name() from Left,
 *          not from Right.
 * @run main InterfaceMethodInheritanceDiamond
 */

interface Top {
    default String name() { return "unnamed"; }
}

interface Left extends Top {
    default String name() { return getClass().getName(); }
}

interface Right extends Top {}

interface Bottom extends Left, Right {}

public class InterfaceMethodInheritanceDiamond {
    public static void main(String[] args) {
        Bottom b = new Bottom() {};
        String expected = b.getClass().getName();
        String actual = b.name();
        if (!expected.equals(actual))
            throw new AssertionError("name(): " + actual + " != " + expected);
        System.out.println("PASS");
    }
}
