/*
 * @test
 * @summary JLS 11.1.3: asynchronous exceptions are instances of VirtualMachineError
 *          subclasses; StackOverflowError and OutOfMemoryError are examples
 *          thrown when a VM resource limitation prevents normal execution.
 * @run main/othervm -Xmx64m AsynchronousExceptionKinds
 */

public class AsynchronousExceptionKinds {
    static int depth;

    static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        if (!Error.class.isAssignableFrom(VirtualMachineError.class))
            throw new AssertionError("VirtualMachineError is an Error");
        if (!VirtualMachineError.class.isAssignableFrom(StackOverflowError.class))
            throw new AssertionError("StackOverflowError is a VirtualMachineError");
        if (!VirtualMachineError.class.isAssignableFrom(OutOfMemoryError.class))
            throw new AssertionError("OutOfMemoryError is a VirtualMachineError");

        // Resource limitation: unbounded recursion exhausts the stack.
        boolean soe = false;
        try {
            recurse();
        } catch (StackOverflowError e) {
            soe = true;
            if (!(e instanceof VirtualMachineError))
                throw new AssertionError("StackOverflowError is not a VirtualMachineError");
        }
        if (!soe) throw new AssertionError("no StackOverflowError thrown");
        if (depth <= 0) throw new AssertionError("recursion did not execute");

        // Resource limitation: allocation exceeds the -Xmx64m heap cap.
        boolean oom = false;
        try {
            long[] huge = new long[Integer.MAX_VALUE / 2];
            huge[0] = 1L; // unreachable under the heap cap
        } catch (OutOfMemoryError e) {
            oom = true;
            if (!(e instanceof VirtualMachineError))
                throw new AssertionError("OutOfMemoryError is not a VirtualMachineError");
        }
        if (!oom) throw new AssertionError("no OutOfMemoryError thrown");

        // The VM remains usable after the error is thrown.
        byte[] small = new byte[4096];
        small[0] = 42;
        if (small[0] != 42) throw new AssertionError("VM unusable after OutOfMemoryError");

        System.out.println("PASS");
    }
}
