/*
 * @test
 * @summary JVMS 2.10 (Java SE 8): exception handlers are searched in exception
 *          table order and an entry matches when the offset is in [from,to)
 *          and the thrown type is assignable to the handler type; an athrow at
 *          exactly to is not caught.  An uncaught exception terminates the
 *          thread after invoking its UncaughtExceptionHandler, exceptions are
 *          precise (side effects before the throw are visible, after are not),
 *          and the operand of athrow must be a Throwable.
 * @compile ExceptionOrderTable.jasm RangeEndExceptionTable.jasm AthrowOperand.jasm AthrowNonThrowable.jasm
 * @run main ExceptionTableSemanticsTest
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class ExceptionTableSemanticsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int[] preciseArray;

    // Side effects before the throw are visible; the assignment after the
    // throw is not executed.
    static void preciseThrow() {
        preciseArray[0] = 7;
        if (preciseArray[0] == 7) throw new IllegalStateException("precise");
        preciseArray[1] = 9;
    }

    public static void main(String[] args) throws Exception {
        // Handler table order decides which handler runs.
        check(ExceptionOrderTable.exceptionFirst() == 1,
                "Exception entry first catches RuntimeException with result 1");
        check(ExceptionOrderTable.runtimeFirst() == 2,
                "RuntimeException entry first catches RuntimeException with result 2");

        // Range [from,to) includes from and excludes to.
        check(RangeEndExceptionTable.inRange() == 1,
                "athrow inside [from,to) is caught by the handler");
        boolean propagated = false;
        try {
            int r = RangeEndExceptionTable.atEnd();
            throw new AssertionError("athrow at to was caught, returned " + r);
        } catch (RuntimeException expected) {
            propagated = true;
        }
        check(propagated, "athrow exactly at to is not caught and propagates");

        // athrow with a null operand throws NullPointerException.
        boolean npe = false;
        try {
            AthrowOperand.throwNull();
        } catch (NullPointerException expected) {
            npe = true;
        }
        check(npe, "athrow null throws NullPointerException");

        // athrow with a non-Throwable operand is a VerifyError.
        boolean verifyFailed = false;
        try {
            Class.forName("AthrowNonThrowable");
        } catch (VerifyError expected) {
            verifyFailed = true;
        }
        check(verifyFailed, "athrow of a non-Throwable rejected with VerifyError");

        // An uncaught exception terminates the thread; its uncaught exception
        // handler observes the exception.
        final CountDownLatch handled = new CountDownLatch(1);
        final AtomicReference<Throwable> caught = new AtomicReference<Throwable>();
        final AtomicReference<Thread> failedThread = new AtomicReference<Thread>();
        Thread t = new Thread(new Runnable() {
            public void run() {
                throw new RuntimeException("boom");
            }
        });
        t.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread th, Throwable e) {
                failedThread.set(th);
                caught.set(e);
                handled.countDown();
            }
        });
        t.start();
        check(handled.await(5, TimeUnit.SECONDS),
                "UncaughtExceptionHandler invoked for uncaught exception");
        t.join(5000);
        check(!t.isAlive(), "thread terminated after uncaught exception");
        check(failedThread.get() == t, "handler received the failing thread");
        check(caught.get() instanceof RuntimeException
                && "boom".equals(caught.get().getMessage()),
                "handler received the thrown exception");

        // Exceptions are precise.
        preciseArray = new int[2];
        boolean thrown = false;
        try {
            preciseThrow();
        } catch (IllegalStateException expected) {
            thrown = true;
        }
        check(thrown, "preciseThrow throws");
        check(preciseArray[0] == 7, "side effect before throw is visible");
        check(preciseArray[1] == 0, "instruction after throw is not evaluated");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
