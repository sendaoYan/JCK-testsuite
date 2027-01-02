/*
 * @test
 * @summary JLS 14.21 (Java SE 8): if statements are always reachable and can
 *          complete normally regardless of a constant condition; a labeled
 *          statement with a reachable break exiting it, a switch statement
 *          with a reachable break or without a default label, a synchronized
 *          statement, and a for statement with a non-constant-true condition
 *          can all complete normally, so following statements are reachable.
 * @run main ReachableStatements
 */

public class ReachableStatements {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int afterIfFalse() {
        int x = 0;
        if (false) {
            x = 3;
        }
        x = 4;   // reachable: an if-then statement can complete normally
        return x;
    }

    static int afterLabeledBreak() {
        l: {
            break l;
        }
        int y = 1;   // reachable: the break exits the labeled statement
        return y;
    }

    static int afterSwitchBreak(int v) {
        int x = 0;
        switch (v) {
            case 1: x = 1; break;
        }
        int y = 2;   // reachable: a reachable break exits the switch
        return x + y;
    }

    static int afterSwitchWithoutDefault(int v) {
        int x = 0;
        switch (v) {
            case 1: x = 1;
        }
        int y = 3;   // reachable: the switch block has no default label
        return x + y;
    }

    int afterSynchronized() {
        synchronized (this) {
        }
        int x = 5;   // reachable: the empty block can complete normally
        return x;
    }

    static int afterForWithCondition() {
        for (int i = 0; i < 10; i++) {
        }
        int x = 6;   // reachable: the condition is not constant true
        return x;
    }

    public static void main(String[] args) {
        check(afterIfFalse() == 4, "statement after if(false) is reachable");
        check(afterLabeledBreak() == 1, "statement after labeled break is reachable");
        check(afterSwitchBreak(1) == 3, "statement after switch with break is reachable");
        check(afterSwitchWithoutDefault(9) == 3, "statement after switch without default is reachable");
        check(new ReachableStatements().afterSynchronized() == 5,
                "statement after synchronized block is reachable");
        check(afterForWithCondition() == 6, "statement after for with condition is reachable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
