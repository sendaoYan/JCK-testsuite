/*
 * @test
 * @summary JLS 8.9.3 (Java SE 8): valueOf(String) throws IllegalArgumentException
 *          for an unknown name, and values() returns a newly allocated array on
 *          each invocation.
 * @run main EnumValueOfAndValuesSemantics
 */

public class EnumValueOfAndValuesSemantics {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum E { A, B }

    public static void main(String[] args) {
        check(E.valueOf("A") == E.A, "valueOf returns the matching constant");
        try {
            E.valueOf("Z");
            throw new AssertionError("expected IllegalArgumentException for unknown constant name");
        } catch (IllegalArgumentException expected) {
            // unknown constant name
        }

        E[] v1 = E.values();
        E[] v2 = E.values();
        check(v1 != v2, "values() returns a fresh array each time");
        check(v1.length == 2 && v1[0] == E.A && v1[1] == E.B, "values() order and contents");
        v1[0] = E.B;
        check(v2[0] == E.A, "modifying one returned array does not affect another");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
