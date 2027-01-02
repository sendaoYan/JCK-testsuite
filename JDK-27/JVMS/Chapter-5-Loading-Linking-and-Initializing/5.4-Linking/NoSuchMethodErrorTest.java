/*
 * @test
 * @summary JVMS 5.4.3: resolution of a symbolic reference to a method that does
 *          not exist on the referenced class fails with NoSuchMethodError.
 *          Loading the referencing class itself succeeds; the error is thrown
 *          at the point of use (the invokestatic) and repeated resolution
 *          attempts fail with the same error type.
 * @compile NoSuchMethodErrorAccessor.jasm
 * @run main NoSuchMethodErrorTest
 */

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class NoSuchMethodErrorTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Loading the accessor class must not fail: the resolution error is
        // required to be thrown at the point of use, not during class loading.
        Class<?> c = Class.forName("NoSuchMethodErrorAccessor");
        check(c != null, "NoSuchMethodErrorAccessor loads without error");
        Method call = c.getMethod("call");

        Class<?> firstType = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            Throwable cause = null;
            try {
                call.invoke(null);
            } catch (InvocationTargetException e) {
                cause = e.getCause();
            } catch (Throwable t) {
                throw new AssertionError("unexpected exception on attempt "
                        + attempt + ": " + t, t);
            }
            check(cause instanceof NoSuchMethodError,
                    "attempt " + attempt + ": missing method resolution rejected "
                            + "with NoSuchMethodError itself (got "
                            + (cause == null ? "no exception" : cause.getClass().getName()) + ")");
            if (attempt == 0) {
                firstType = cause.getClass();
            } else {
                check(cause.getClass() == firstType,
                        "subsequent resolution fails with the same error type");
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
