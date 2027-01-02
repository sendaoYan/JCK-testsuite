/*
 * @test
 * @summary JLS 11.1.2 / 11.1.3 (Java SE 8): an internal error or resource
 *          limitation causes a subclass of VirtualMachineError to be thrown;
 *          StackOverflowError may be thrown synchronously by method invocation.
 * @run main/othervm -Xss512k StackOverflowErrorSynchronous
 */

public class StackOverflowErrorSynchronous {
    static int passed;
    static int depth;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        boolean caught = false;
        try {
            recurse();
        } catch (StackOverflowError expected) {
            caught = true;
            check(expected instanceof VirtualMachineError,
                  "StackOverflowError is a VirtualMachineError");
            check(depth > 0, "synchronous overflow occurred during recursive invocation: depth=" + depth);
        }
        check(caught, "unbounded recursion throws StackOverflowError synchronously");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
