/*
 * @test
 * @summary JVMS 5.4.4: resolution enforces access control, so a symbolic
 *          reference to a private field of a different class fails with
 *          IllegalAccessError.  Loading the referencing class itself succeeds;
 *          the error is thrown at the point of use (the getstatic) and repeated
 *          resolution attempts fail with the same error type (JVMS 5.4.3).
 * @compile IllegalAccessErrorTarget.java IllegalAccessErrorAccessor.jasm
 * @run main IllegalAccessErrorTest
 */

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class IllegalAccessErrorTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // Loading the accessor class must not fail: the resolution error is
        // required to be thrown at the point of use, not during class loading.
        Class<?> c = Class.forName("IllegalAccessErrorAccessor");
        check(c != null, "IllegalAccessErrorAccessor loads without error");
        Method read = c.getMethod("read");

        Class<?> firstType = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            Throwable cause = null;
            try {
                read.invoke(null);
            } catch (InvocationTargetException e) {
                cause = e.getCause();
            } catch (Throwable t) {
                throw new AssertionError("unexpected exception on attempt "
                        + attempt + ": " + t, t);
            }
            check(cause instanceof IllegalAccessError,
                    "attempt " + attempt + ": private field access across classes "
                            + "rejected with IllegalAccessError itself (got "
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
