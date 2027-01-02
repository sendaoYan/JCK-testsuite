/*
 * @test
 * @summary JVMS 4.10.1.9: invokedynamic may not name <init>/<clinit>; the
 *          invokeinterface Count operand must equal the argument size and the
 *          correct Count verifies and dispatches.
 * @compile InvokeDynamicAndInterfaceCount.jasm
 * @run main InvokeDynamicNameAndInterfaceCountTest
 */

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class InvokeDynamicNameAndInterfaceCountTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public interface Intf {
        String speak();
    }

    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        return new ConstantCallSite(
                lookup.findStatic(InvokeDynamicNameAndInterfaceCountTest.class, "target", type));
    }

    public static String target() { return "ok"; }

    public static void main(String[] args) throws Exception {
        try {
            Class.forName("BadIndyName");
            check(false, "BadIndyName was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage().contains("Illegal call to internal method"),
                    "BadIndyName message, got: " + e.getMessage());
        }

        try {
            Class.forName("BadCount");
            check(false, "BadCount was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage().contains("Inconsistent args count operand in invokeinterface"),
                    "BadCount message, got: " + e.getMessage());
        }

        Class<?> good = Class.forName("GoodCount");
        Object r = good.getMethod("good", Intf.class).invoke(null, (Intf) () -> "hi");
        check("hi".equals(r), "invokeinterface with Count=1 dispatches, got " + r);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
