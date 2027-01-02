/*
 * @test
 * @summary JLS 8.4.6 (Example 8.4.6-1): a type variable may appear in a throws
 *          clause; a generic method declared "throws E" propagates the checked
 *          exception instantiated by the caller, so the caller only needs to
 *          catch that specific exception type.
 * @run main GenericThrowsPropagates
 */

import java.io.FileNotFoundException;

interface PrivilegedExceptionAction<E extends Exception> {
    void run() throws E;
}

class AccessController {
    public static <E extends Exception>
    Object doPrivileged(PrivilegedExceptionAction<E> action) throws E {
        action.run();
        return "success";
    }
}

public class GenericThrowsPropagates {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        try {
            Object r = AccessController.doPrivileged(
                new PrivilegedExceptionAction<FileNotFoundException>() {
                    public void run() throws FileNotFoundException { }
                });
            check("success".equals(r), "action completed");
            AccessController.doPrivileged(
                new PrivilegedExceptionAction<FileNotFoundException>() {
                    public void run() throws FileNotFoundException {
                        throw new FileNotFoundException("missing");
                    }
                });
            throw new AssertionError("expected FileNotFoundException");
        } catch (FileNotFoundException expected) {
            check("missing".equals(expected.getMessage()), "FileNotFoundException propagated");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
