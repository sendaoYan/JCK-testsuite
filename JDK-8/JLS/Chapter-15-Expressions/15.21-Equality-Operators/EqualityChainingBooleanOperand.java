/*
 * @test
 * @summary JLS 15.21 (Java SE 8): equality operators are left-associative, so
 *          a == b == c parses as (a == b) == c and c must be of type boolean or
 *          Boolean; when it is, the chain compiles and compares the boolean
 *          result of the left comparison.
 * @run main EqualityChainingBooleanOperand
 */

public class EqualityChainingBooleanOperand {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check((1 == 1 == true), "(1 == 1) == true is true");
        check(!(1 == 1 == false), "(1 == 1) == false is false");
        check((1 == 2 == false), "(1 == 2) == false is true");
        check(!(1 == 2 == true), "(1 == 2) == true is false");
        check((1 == 1) == (2 == 2), "boolean results compared with ==");
        check((1 < 2 == 3 < 4), "a < b == c < d compares both relational results");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
