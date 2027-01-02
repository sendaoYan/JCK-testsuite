/*
 * @test
 * @summary JVMS 4.10.1.9: invokespecial <init> requires a void descriptor,
 *          pops an uninitialized instance and substitutes the initialized
 *          class type everywhere in the frame, may only invoke the <init> of
 *          the uninitialized instance's own class (or this/superclass for
 *          uninitializedThis), and a second initialization is illegal.
 * @compile SpecInitDoubleSuper.jasm SpecInitOnInitialized.jasm SpecInitWrongObject.jasm SpecInitOtherClass.jasm SpecInitBadDescriptor.jasm SpecInitRewriteGood.jasm SpecInitTwoCopiesGood.jasm
 * @run main InvokespecialInitVerificationTest
 */

public class InvokespecialInitVerificationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String name, String msgPart) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
            if (e.getMessage() != null) {
                check(e.getMessage().contains(msgPart),
                        name + " message contains '" + msgPart + "', got: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("SpecInitDoubleSuper", "Bad operand type when invoking <init>");
        expectVerify("SpecInitOnInitialized", "Bad operand type when invoking <init>");
        expectVerify("SpecInitWrongObject", "Call to wrong <init> method");
        expectVerify("SpecInitOtherClass", "Call to wrong <init> method");

        // A method named <init> with a non-void descriptor is rejected during
        // format checking by HotSpot 8 (ClassFormatError rather than the
        // VerifyError one might expect from the 4.10.1.9 rule).
        Throwable t = null;
        try {
            Class.forName("SpecInitBadDescriptor");
        } catch (Throwable x) {
            t = x;
        }
        check(t instanceof ClassFormatError,
                "non-void <init> descriptor -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("has illegal signature \"()I\""),
                "non-void <init> message, got: " + (t == null ? null : t.getMessage()));

        // Positive: invokespecial <init> rewrites all uninitialized(offset)
        // copies (local and dup'd stack copy) to the initialized class type.
        Class<?> rewrite = Class.forName("SpecInitRewriteGood");
        Object r1 = rewrite.getMethod("good").invoke(null);
        check(r1 != null && r1.getClass().getName().equals("SpecInitRewriteGood"),
                "stored uninitialized copy is rewritten to SpecInitRewriteGood, got " + r1);
        Class<?> two = Class.forName("SpecInitTwoCopiesGood");
        Object r2 = two.getMethod("good").invoke(null);
        check(r2 != null && r2.getClass().getName().equals("SpecInitTwoCopiesGood"),
                "dup copies are rewritten to SpecInitTwoCopiesGood, got " + r2);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
