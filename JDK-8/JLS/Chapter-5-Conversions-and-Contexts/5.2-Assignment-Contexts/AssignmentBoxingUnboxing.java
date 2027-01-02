/*
 * @test
 * @summary JLS 5.2 (Java SE 8): assignment contexts allow a boxing conversion
 *          optionally followed by a widening reference conversion, and an
 *          unboxing conversion optionally followed by a widening primitive
 *          conversion. Unboxing null throws NullPointerException. Also
 *          verifies the output of Example 5.2-1.
 * @run main AssignmentBoxingUnboxing
 */

public class AssignmentBoxingUnboxing {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // unboxing followed by widening primitive conversion
        long l = Integer.valueOf(1);
        check(l == 1L, "Integer -> int -> long");
        double d2 = Integer.valueOf(2);
        check(d2 == 2.0, "Integer -> int -> double");

        // boxing followed by widening reference conversion
        Number n = 1;
        check(n instanceof Integer && n.intValue() == 1, "int -> Integer -> Number");
        java.io.Serializable s = true;
        check(s instanceof Boolean && ((Boolean) s).booleanValue(), "boolean -> Boolean -> Serializable");
        Object o = 'c';
        check(o instanceof Character, "char -> Character -> Object");

        // Example 5.2-1
        short s1 = 12;
        float f = s1;
        check(("" + f).equals("12.0"), "f=12.0");
        char c = '\u0123';
        long l2 = c;
        check(Long.toString(l2, 16).equals("123"), "l=0x123");
        f = 1.23f;
        double d = f;
        check(("" + d).equals("1.2300000190734863"), "d=1.2300000190734863");

        // unboxing a null reference throws NullPointerException
        Integer nul = null;
        try {
            int x = nul;
            throw new AssertionError("expected NullPointerException, got " + x);
        } catch (NullPointerException expected) {
            passed++;
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
