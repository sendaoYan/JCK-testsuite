/*
 * @test
 * @summary JVMS 4.10.1.9: invokespecial <init> constraints -- an
 *          uninitializedThis receiver must call the current class or direct
 *          superclass <init>, a new-object instance may be initialized only
 *          once, an initialized this cannot be initialized again, and <init>
 *          cannot be invoked with invokevirtual.
 * @compile InitMethodInvocationConstraints.jasm
 * @run main InitMethodInvocationConstraintsTest
 */

public class InitMethodInvocationConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls, String msgPart) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    cls + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("SkipMiddle", "Bad <init> method call");
        expectVerify("CallOther", "Bad <init> method call");
        expectVerify("DoubleInit", "Bad operand type when invoking <init>");
        expectVerify("InitTwiceThis", "Bad operand type when invoking <init>");
        expectVerify("InitInvokeVirtual", "Illegal call to internal method");

        Class<?> good = Class.forName("GoodInit");
        good.getMethod("good").invoke(null);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
