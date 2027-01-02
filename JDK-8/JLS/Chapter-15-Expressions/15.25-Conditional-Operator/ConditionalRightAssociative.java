/*
 * @test
 * @summary JLS 15.25 (Java SE 8): the conditional operator is syntactically
 *          right-associative, so a ? b : c ? d : e means a ? b : (c ? d : e).
 *          If it grouped left-to-right, (a ? b : c) ? d : e would mix an int
 *          and a boolean operand and fail to compile.
 * @run main ConditionalRightAssociative
 */

public class ConditionalRightAssociative {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean cond(boolean v) { return v; }

    public static void main(String[] args) {
        int a = 0, b = 1, c = 2;
        check((cond(true) ? a : cond(true) ? b : c) == a,
              "true ? a : (true ? b : c) selects a");
        check((cond(false) ? a : cond(true) ? b : c) == b,
              "false ? a : (true ? b : c) selects b");
        check((cond(false) ? a : cond(false) ? b : c) == c,
              "false ? a : (false ? b : c) selects c");
        int d = 3, e = 4, f = 5;
        check((cond(false) ? a : cond(true) ? d : cond(false) ? e : f) == d,
              "four-way right-associative conditional selects d");
        check((cond(false) ? a : cond(false) ? d : cond(false) ? e : f) == f,
              "four-way right-associative conditional selects f");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
