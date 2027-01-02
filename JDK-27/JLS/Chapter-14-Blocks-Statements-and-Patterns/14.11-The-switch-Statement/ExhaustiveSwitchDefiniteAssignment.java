/*
 * @test
 * @summary JLS 14.11.1.1: after an exhaustive switch statement that assigns a
 *          variable on every path, the variable is definitely assigned.
 * @run main ExhaustiveSwitchDefiniteAssignment
 */

public class ExhaustiveSwitchDefiniteAssignment {
    static int stringSwitch(String s) {
        int r;
        switch (s) {
            case String str -> r = str.length();
            case null -> r = -1;
        }
        return r;
    }

    static int stringSwitchWithoutNull(String s) {
        int r;
        switch (s) {
            case String str -> r = str.length();
        }
        return r;
    }

    sealed interface Shape permits Circle, Square { }
    record Circle(int r) implements Shape { }
    record Square(int s) implements Shape { }

    static int sealedSwitch(Shape sh) {
        int r;
        switch (sh) {
            case Circle c -> r = c.r();
            case Square q -> r = q.s();
        }
        return r;
    }

    public static void main(String[] args) {
        if (stringSwitch("abc") != 3) throw new AssertionError("string");
        if (stringSwitch(null) != -1) throw new AssertionError("null");
        if (stringSwitchWithoutNull("abcd") != 4) throw new AssertionError("string without null");
        if (sealedSwitch(new Circle(5)) != 5) throw new AssertionError("Circle");
        if (sealedSwitch(new Square(6)) != 6) throw new AssertionError("Square");
        System.out.println("PASS");
    }
}
