/*
 * @test
 * @summary JLS 17.2.2: notify and notifyAll on an object whose wait set is
 *          empty do nothing and do not throw, as long as the monitor is held.
 * @run main NotifyEmptyWaitSetNoOp
 */

public class NotifyEmptyWaitSetNoOp {
    public static void main(String[] args) {
        Object fresh = new Object();
        synchronized (fresh) {
            fresh.notify();
            fresh.notifyAll();
            fresh.notify();
        }
        Object reused = new Object();
        synchronized (reused) {
            reused.notify();   // never waited on
            reused.notifyAll();
        }
        System.out.println("PASS");
    }
}
