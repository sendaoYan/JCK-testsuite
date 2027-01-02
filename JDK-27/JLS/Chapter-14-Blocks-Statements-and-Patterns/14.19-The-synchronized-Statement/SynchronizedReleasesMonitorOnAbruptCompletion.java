/*
 * @test
 * @summary JLS 14.19: if the Block of a synchronized statement completes
 *          abruptly for any reason, the monitor is unlocked and the
 *          synchronized statement completes abruptly for the same reason.
 * @run main SynchronizedReleasesMonitorOnAbruptCompletion
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SynchronizedReleasesMonitorOnAbruptCompletion {
    static final Object lock = new Object();
    static volatile Throwable aThrown;
    static volatile Throwable bThrown;

    public static void main(String[] args) throws Exception {
        CountDownLatch aLocked = new CountDownLatch(1);
        CountDownLatch releaseA = new CountDownLatch(1);
        CountDownLatch bReady = new CountDownLatch(1);
        CountDownLatch bEntered = new CountDownLatch(1);

        Thread a = new Thread(() -> {
            try {
                synchronized (lock) {
                    aLocked.countDown();
                    releaseA.await(10, TimeUnit.SECONDS);
                    throw new IllegalStateException("block-abrupt");
                }
            } catch (IllegalStateException e) {
                aThrown = e;
            } catch (InterruptedException e) {
                aThrown = e;
            }
        });
        Thread b = new Thread(() -> {
            bReady.countDown();
            synchronized (lock) {
                bEntered.countDown();
            }
        });

        a.start();
        if (!aLocked.await(10, TimeUnit.SECONDS)) throw new AssertionError("A did not lock");
        b.start();
        if (!bReady.await(10, TimeUnit.SECONDS)) throw new AssertionError("B did not start");
        releaseA.countDown();
        if (!bEntered.await(10, TimeUnit.SECONDS))
            throw new AssertionError("B did not enter after A's abrupt completion released the monitor");
        a.join(10000);
        b.join(10000);
        if (aThrown == null || !(aThrown instanceof IllegalStateException))
            throw new AssertionError("A throwable: " + aThrown);
        if (!"block-abrupt".equals(aThrown.getMessage()))
            throw new AssertionError("A message: " + aThrown.getMessage());
        if (bThrown != null) throw new AssertionError("B throwable: " + bThrown);
        System.out.println("PASS");
    }
}
