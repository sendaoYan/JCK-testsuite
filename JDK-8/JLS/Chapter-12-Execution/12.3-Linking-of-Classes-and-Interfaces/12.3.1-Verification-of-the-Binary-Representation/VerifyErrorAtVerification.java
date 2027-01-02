/*
 * @test
 * @summary JLS 12.3.1 (Java SE 8): if an error occurs during verification, an instance
 *          of VerifyError (a subclass of LinkageError) is thrown at the point in the
 *          program that caused the class to be verified.
 * @compile VerifyErrorAtVerification.java BadVerification.jasm
 * @run main VerifyErrorAtVerification
 */

public class VerifyErrorAtVerification {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        check(LinkageError.class.isAssignableFrom(VerifyError.class),
                "VerifyError is a LinkageError subclass");
        boolean thrown = false;
        try {
            Class.forName("BadVerification");
        } catch (VerifyError expected) {
            thrown = true;
            check(expected instanceof LinkageError, "VerifyError is a LinkageError");
        } catch (Throwable t) {
            throw new AssertionError("expected VerifyError, got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
        check(thrown, "invalid binary rejected with VerifyError at verification point");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
