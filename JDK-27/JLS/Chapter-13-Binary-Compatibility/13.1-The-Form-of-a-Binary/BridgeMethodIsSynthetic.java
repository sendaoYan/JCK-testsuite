/*
 * @test
 * @summary JLS 13.1: a construct emitted by a Java compiler that does not correspond
 *          to a construct declared explicitly or implicitly in source code must
 *          be marked as synthetic; the bridge method emitted for a covariant
 *          return override is synthetic while the source-declared method is not.
 * @run main BridgeMethodIsSynthetic
 */

import java.lang.reflect.Method;
public class BridgeMethodIsSynthetic {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Method stringM = null;
        Method bridgeM = null;
        for (Method m : D.class.getDeclaredMethods()) {
            if (!m.getName().equals("m")) continue;
            if (m.getReturnType() == String.class) stringM = m;
            else if (m.getReturnType() == Object.class) bridgeM = m;
        }
        check(stringM != null, "source-declared String m() is present");
        check(bridgeM != null, "compiler-emitted Object m() bridge is present");
        check(!stringM.isSynthetic(), "source-declared String m() is not synthetic");
        check(bridgeM.isSynthetic(), "compiler-emitted bridge Object m() is marked synthetic");
        check(bridgeM.isBridge(), "compiler-emitted bridge Object m() is marked ACC_BRIDGE");
        check(stringM.invoke(new D()).equals("D"), "D.m() returns D");
        System.out.println("PASS (" + passed + " assertions)");
    }

    static class B { Object m() { return "B"; } }
    static class D extends B { @Override String m() { return "D"; } }
}
