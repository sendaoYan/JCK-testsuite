/*
 * @test
 * @summary JVMS 4.10.1.9 (invokevirtual, invokestatic, invokeinterface): the
 *          verifier rejects a method whose operand-stack types do not match
 *          the invoke descriptor, an invoke naming <init>, and an
 *          invokeinterface whose Count operand does not equal the argument
 *          size.  A Methodref naming <clinit> is already malformed per JVMS
 *          4.4.2 (ClassFormatError); valid invokes execute normally.
 * @compile InvokeVerifyRules.jasm
 * @run main InvokeVerifyRulesTest
 */

public class InvokeVerifyRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerifyError("InvokeVirtualArgMismatch");
        expectVerifyError("InvokeVirtualInitName");
        expectVerifyError("InvokeStaticInitName");
        expectVerifyError("InvokeInterfaceArgMismatch");
        expectVerifyError("InvokeInterfaceCountTooBig");
        expectVerifyError("InvokeInterfaceCountTooSmall");

        Class<?> good = Class.forName("InvokeVerifyGood");
        Object inst = good.getDeclaredConstructor().newInstance();
        java.util.List<Object> list = new java.util.ArrayList<Object>();
        int r = (Integer) good.getMethod("use",
                good, java.util.List.class, Runnable.class)
                .invoke(null, inst, list, new Runnable() { public void run() { } });
        check(r == 7, "valid invokevirtual/invokestatic/invokeinterface executes");
        check(list.size() == 1 && list.get(0) == null, "invokeinterface List.add appended null");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
