/*
 * @test
 * @summary JVMS 6.5: athrow clears the operand stack and delivers only the
 *          thrown object to the matching handler; a synchronized method
 *          releases its monitor on abrupt athrow completion and on normal
 *          ireturn; monitorenter blocks while another thread holds the monitor
 *          and resumes after monitorexit; monitorexit on null throws NPE and
 *          monitorexit by a non-owner thread throws IllegalMonitorStateException;
 *          a synchronized method with an extra monitorenter that throws does
 *          not leak the monitor on frame unwind.
 * @compile MonitorBlockingOps.jasm
 * @run main MonitorBlockingOpsTest
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class MonitorBlockingOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        RuntimeException ex = new RuntimeException("marker");
        Throwable got = MonitorBlockingOps.throwClearsStack(ex);
        check(got == ex, "handler receives the exact thrown object");

        // synchronized method releases monitor on abrupt completion
        final MonitorBlockingOps obj = new MonitorBlockingOps();
        try {
            obj.throwSync();
            throw new AssertionError("throwSync did not throw");
        } catch (RuntimeException e) {
            check("sync-throw".equals(e.getMessage()), "throwSync propagates exception");
        }
        final CountDownLatch acq1 = new CountDownLatch(1);
        Thread t1 = new Thread(() -> { synchronized (obj) { acq1.countDown(); } });
        t1.start();
        check(acq1.await(5, TimeUnit.SECONDS),
              "monitor released after synchronized method completes abruptly via athrow");
        t1.join(5000);

        // synchronized method releases monitor on normal return
        check(obj.returnSync() == 3, "returnSync returns 3");
        final CountDownLatch acq2 = new CountDownLatch(1);
        Thread t2 = new Thread(() -> { synchronized (obj) { acq2.countDown(); } });
        t2.start();
        check(acq2.await(5, TimeUnit.SECONDS),
              "monitor released after synchronized method returns normally");
        t2.join(5000);

        // monitorenter blocks while another thread owns the monitor
        final Object lock = new Object();
        final CountDownLatch held = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch entered = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            try {
                MonitorBlockingOps.hold(lock, held, release);
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }, "holder");
        holder.start();
        check(held.await(5, TimeUnit.SECONDS), "holder acquired monitor");

        Thread contender = new Thread(() -> {
            try {
                MonitorBlockingOps.enterSignal(lock, entered);
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }, "contender");
        contender.start();
        check(!entered.await(300, TimeUnit.MILLISECONDS),
              "monitorenter blocks while another thread holds the monitor");
        release.countDown();
        check(entered.await(5, TimeUnit.SECONDS),
              "monitorenter proceeds after monitorexit releases the monitor");
        holder.join(5000);
        contender.join(5000);
        check(!holder.isAlive() && !contender.isAlive(), "monitor threads finished");

        // monitorexit on null
        try {
            MonitorBlockingOps.exitNull();
            throw new AssertionError("monitorexit null did not throw");
        } catch (NullPointerException e) {
            check(true, "monitorexit null throws NPE");
        }

        // monitorexit by a thread that does not own the monitor
        final Object lock2 = new Object();
        final CountDownLatch done = new CountDownLatch(1);
        final Throwable[] result = new Throwable[1];
        synchronized (lock2) {
            Thread t3 = new Thread(() -> {
                try {
                    MonitorBlockingOps.exitOnly(lock2);
                } catch (Throwable t) {
                    result[0] = t;
                } finally {
                    done.countDown();
                }
            });
            t3.start();
            check(done.await(5, TimeUnit.SECONDS), "non-owner monitorexit completed");
            t3.join(5000);
        }
        check(result[0] instanceof IllegalMonitorStateException,
              "monitorexit by non-owner thread -> IllegalMonitorStateException, got " + result[0]);


        // Synchronized method with an extra monitorenter that throws: the
        // monitor must not leak when the frame unwinds (HotSpot also replaces
        // the exception with IllegalMonitorStateException).
        final MonitorBlockingOps obj3 = new MonitorBlockingOps();
        Throwable structured = null;
        try {
            obj3.extraEnterThenThrow();
        } catch (Throwable t) {
            structured = t;
        }
        check(structured instanceof IllegalMonitorStateException
              || structured instanceof RuntimeException,
              "extra monitorenter + athrow yields IMSE or original exception, got " + structured);
        final CountDownLatch acq3 = new CountDownLatch(1);
        Thread t4 = new Thread(() -> { synchronized (obj3) { acq3.countDown(); } });
        t4.start();
        check(acq3.await(5, TimeUnit.SECONDS),
              "monitor released after synchronized method with mismatched monitorenter/athrow");
        t4.join(5000);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
