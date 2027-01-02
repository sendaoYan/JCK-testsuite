/*
 * @test
 * @summary JLS 11.1.1 (Java SE 8): Exception and Error are direct subclasses of
 *          Throwable; RuntimeException is a direct subclass of Exception; Error
 *          is separate so that catch (Exception e) does not catch errors.
 * @run main ExceptionHierarchyDirectSuperclasses
 */

public class ExceptionHierarchyDirectSuperclasses {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(Exception.class.getSuperclass() == Throwable.class,
              "Exception is a direct subclass of Throwable");
        check(Error.class.getSuperclass() == Throwable.class,
              "Error is a direct subclass of Throwable");
        check(RuntimeException.class.getSuperclass() == Exception.class,
              "RuntimeException is a direct subclass of Exception");
        check(Throwable.class.getSuperclass() == Object.class,
              "Throwable is a direct subclass of Object");

        boolean caughtByException = false;
        boolean caughtByError = false;
        try {
            try {
                throw new Error("an error");
            } catch (Exception e) {
                caughtByException = true;
            }
        } catch (Error e) {
            caughtByError = true;
            check("an error".equals(e.getMessage()), "outer catch (Error) received the Error");
        }
        check(!caughtByException, "catch (Exception) does not catch Error");
        check(caughtByError, "Error propagates past catch (Exception)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
