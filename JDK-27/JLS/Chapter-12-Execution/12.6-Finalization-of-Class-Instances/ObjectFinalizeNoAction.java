/*
 * @test
 * @summary JLS 12.6: the class Object has a protected method called finalize
 *          which takes no action.
 * @run main ObjectFinalizeNoAction
 */

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ObjectFinalizeNoAction {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Sub {
        @SuppressWarnings("removal")
        boolean callSuperFinalize() throws Throwable {
            super.finalize();   // invokes Object.finalize, which takes no action
            return true;
        }
    }

    public static void main(String[] args) throws Throwable {
        Method m = Object.class.getDeclaredMethod("finalize");
        check(Modifier.isProtected(m.getModifiers()), "Object.finalize is protected");
        check(!Modifier.isStatic(m.getModifiers()), "Object.finalize is an instance method");
        check(m.getReturnType() == void.class, "Object.finalize returns void");
        check(m.getParameterCount() == 0, "Object.finalize takes no parameters");

        Sub s = new Sub();
        check(s.callSuperFinalize(), "Object.finalize completes normally without taking any action");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
