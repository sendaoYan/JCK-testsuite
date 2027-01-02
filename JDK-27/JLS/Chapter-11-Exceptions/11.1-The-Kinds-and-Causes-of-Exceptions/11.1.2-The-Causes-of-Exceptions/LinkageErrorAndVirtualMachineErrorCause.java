/*
 * @test
 * @summary JLS 11.1.2: an error while loading/linking/initializing throws a
 *          subclass of LinkageError; an internal error or resource limitation
 *          throws a subclass of VirtualMachineError. Both are subclasses of Error.
 * @run main LinkageErrorAndVirtualMachineErrorCause
 */

public class LinkageErrorAndVirtualMachineErrorCause {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class InitFails {
        static {
            if (System.nanoTime() != 0) throw new RuntimeException("initialization failure");
        }
    }

    static int depth;
    static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        check(Error.class.isAssignableFrom(LinkageError.class), "LinkageError is an Error");
        check(Error.class.isAssignableFrom(VirtualMachineError.class), "VirtualMachineError is an Error");

        check(LinkageError.class.isAssignableFrom(NoClassDefFoundError.class),
              "NoClassDefFoundError is a LinkageError");
        check(LinkageError.class.isAssignableFrom(VerifyError.class),
              "VerifyError is a LinkageError");
        check(LinkageError.class.isAssignableFrom(ClassFormatError.class),
              "ClassFormatError is a LinkageError");

        check(VirtualMachineError.class.isAssignableFrom(OutOfMemoryError.class),
              "OutOfMemoryError is a VirtualMachineError");
        check(VirtualMachineError.class.isAssignableFrom(StackOverflowError.class),
              "StackOverflowError is a VirtualMachineError");

        // An error while initializing throws ExceptionInInitializerError (a LinkageError).
        boolean eie = false;
        try {
            new InitFails();
        } catch (ExceptionInInitializerError e) {
            eie = true;
            check(e instanceof LinkageError, "ExceptionInInitializerError is a LinkageError");
        }
        check(eie, "initialization failure throws ExceptionInInitializerError");

        // Subsequent use of the erroneous class throws NoClassDefFoundError (a LinkageError).
        boolean ncdfe = false;
        try {
            new InitFails();
        } catch (NoClassDefFoundError e) {
            ncdfe = true;
            check(e instanceof LinkageError, "NoClassDefFoundError is a LinkageError");
        }
        check(ncdfe, "re-use of erroneous class throws NoClassDefFoundError");

        // A resource limitation throws a VirtualMachineError subclass.
        boolean soe = false;
        try {
            recurse();
        } catch (StackOverflowError e) {
            soe = true;
            check(e instanceof VirtualMachineError, "StackOverflowError is a VirtualMachineError");
        }
        check(soe, "resource limitation throws StackOverflowError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
