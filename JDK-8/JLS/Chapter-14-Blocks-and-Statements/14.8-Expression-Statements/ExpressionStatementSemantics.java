/*
 * @test
 * @summary JLS 14.8 (Java SE 8): assignment, pre/post increment and decrement,
 *          method invocation, and class instance creation expressions are
 *          statement expressions; if an expression statement has a value, the
 *          value is discarded and execution completes normally.
 * @run main ExpressionStatementSemantics
 */

public class ExpressionStatementSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int calls;

    static int compute() {
        calls++;
        return 99;
    }

    int field = 5;

    int bump() {
        return ++field;
    }

    public static void main(String[] args) {
        int x = 0;
        x = 1;          // assignment
        x += 2;
        x++;            // post-increment
        ++x;            // pre-increment
        x--;            // post-decrement
        --x;            // pre-decrement
        check(x == 3, "assignment and increment/decrement statements: x=" + x);

        new Object();   // class instance creation
        new StringBuilder("discarded");
        compute();      // method invocation whose value is discarded
        check(calls == 1, "method invocation statement executed");

        ExpressionStatementSemantics e = new ExpressionStatementSemantics();
        e.toString();   // method invocation value discarded
        e.bump();       // increments field, returned value discarded
        check(e.field == 6, "returned value discarded but side effect kept: field=" + e.field);

        int y = 0;
        y = compute();  // value used, not discarded
        check(y == 99 && calls == 2, "assignment expression value usable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
