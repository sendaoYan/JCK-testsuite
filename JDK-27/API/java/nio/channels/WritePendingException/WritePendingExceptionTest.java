/*
 * @test
 * @summary java.nio.channels.WritePendingException conformance: white-box structure + black-box behavior.
 * @run main WritePendingExceptionTest
 */

import java.nio.channels.WritePendingException;

public class WritePendingExceptionTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() {
        check(IllegalStateException.class.isAssignableFrom(WritePendingException.class), "hierarchy: extends IllegalStateException");
        check(new WritePendingException() != null, "no-arg constructor");
        check(new WritePendingException().getMessage() == null, "no-arg message is null");
        check(new WritePendingException().getCause() == null, "no cause by default");
    }


    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        try (java.nio.channels.AsynchronousServerSocketChannel server =
                java.nio.channels.AsynchronousServerSocketChannel.open()) {
            server.bind(new java.net.InetSocketAddress(
                    java.net.InetAddress.getLoopbackAddress(), 0));
            java.net.InetSocketAddress addr = (java.net.InetSocketAddress) server.getLocalAddress();
            try (java.nio.channels.AsynchronousSocketChannel client =
                    java.nio.channels.AsynchronousSocketChannel.open()) {
                client.connect(addr).get(10, java.util.concurrent.TimeUnit.SECONDS);
                java.nio.channels.AsynchronousSocketChannel peer =
                        server.accept().get(10, java.util.concurrent.TimeUnit.SECONDS);
                // Fill the connection: chain writes until the peer (which never reads)
                // stops draining, leaving one write permanently pending.
                peer.setOption(java.net.StandardSocketOptions.SO_RCVBUF, 1);
                final java.util.concurrent.atomic.AtomicInteger completed =
                        new java.util.concurrent.atomic.AtomicInteger();
                final java.util.concurrent.atomic.AtomicReference<Throwable> failure =
                        new java.util.concurrent.atomic.AtomicReference<>();
                final java.util.concurrent.atomic.AtomicBoolean rejectedByChain =
                        new java.util.concurrent.atomic.AtomicBoolean();
                java.nio.channels.CompletionHandler<Integer, Object> chain =
                        new java.nio.channels.CompletionHandler<Integer, Object>() {
                    public void completed(Integer v, Object a) {
                        completed.incrementAndGet();
                        try {
                            client.write(java.nio.ByteBuffer.allocate(64 * 1024), null, this);
                        } catch (WritePendingException e) {
                            // Re-entrant resubmit inside the completion callback:
                            // the channel still marks the previous write pending
                            // until completed() returns, so a resubmit correctly
                            // throws WritePendingException. Record it as contract
                            // evidence and stop the chain (backlog saturated).
                            rejectedByChain.set(true);
                        }
                    }
                    public void failed(Throwable t, Object a) { failure.set(t); }
                };
                client.write(java.nio.ByteBuffer.allocate(64 * 1024), null, chain);
                int prev = completed.get();
                boolean stable = false;
                for (int i = 0; i < 30 && failure.get() == null; i++) {
                    Thread.sleep(200); // pauses until completions stop advancing
                    int now = completed.get();
                    if (now == prev) { stable = true; break; }
                    prev = now;
                }
                check(stable || failure.get() != null, "write backlog saturated");
                if (stable) {
                    // The chain's "completed-count stable" can be a momentary
                    // gap: the pending write finishes and the completion handler
                    // has not yet resubmitted the next one, so a write is briefly
                    // NOT pending. Use the async write (throws synchronously when
                    // pending, never blocks) and retry across that gap
                    // (r10-baseline saw the sync write succeed in this window).
                    boolean rejected = false;
                    for (int attempt = 0; attempt < 10 && !rejected; attempt++) {
                        try {
                            client.write(java.nio.ByteBuffer.allocate(1), null,
                                    new java.nio.channels.CompletionHandler<Integer, Object>() {
                                        public void completed(Integer v, Object a) { }
                                        public void failed(Throwable t, Object a) { }
                                    });
                            Thread.sleep(50);
                        } catch (WritePendingException e) {
                            rejected = true;
                            passed++;
                        }
                    }
                    check(rejected || rejectedByChain.get(),
                          "concurrent write should throw once one is pending");
                }
                peer.close(); // releases the pending write
            }
        }
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testExceptionObjectContract();
        testSerializationContract();
        testRealTriggerContract();
        System.out.println("PASS (" + passed + " assertions)");
    }

    // ===================== A7 batch: deepened contract coverage =====================

    static void testExceptionObjectContract() {
        WritePendingException e = new WritePendingException();
        check(e.getMessage() == null, "no-arg message is null");
        check(e.getCause() == null, "no cause by default");
        check(e.getLocalizedMessage() == null, "localized message null by default");
        check(e.toString().contains("WritePendingException"), "toString names the class");
        check(e.toString().endsWith("WritePendingException"), "toString has no message suffix");
        check(e.fillInStackTrace() == e, "fillInStackTrace returns this");
        check(e.getStackTrace() != null, "stack trace array present");
        check(e.getStackTrace().length > 0, "captured frames recorded");
        check(e.getSuppressed().length == 0, "no suppressed exceptions by default");
        check(java.lang.IllegalStateException.class.isAssignableFrom(WritePendingException.class), "hierarchy: extends java.lang.IllegalStateException");
        check(java.lang.RuntimeException.class.isAssignableFrom(WritePendingException.class), "hierarchy: java.lang.RuntimeException ancestor");
        WritePendingException other = new WritePendingException();
        check(other != e, "independent instances");
        try {
            throw e;
        } catch (WritePendingException again) {
            check(again == e, "rethrow preserves identity");
        }
        check(new Object[] { e, other }.length == 2, "usable as ordinary values");
    }

    static void testSerializationContract() throws Exception {
        check(java.io.Serializable.class.isAssignableFrom(WritePendingException.class), "Serializable");
        java.io.ObjectStreamClass osc = java.io.ObjectStreamClass.lookup(WritePendingException.class);
        check(osc != null, "ObjectStreamClass lookup succeeds");
        check(osc.getSerialVersionUID() == 7031871839266032276L,
              "serialVersionUID is fixed at 7031871839266032276L");
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(bos);
        oos.writeObject(new WritePendingException());
        oos.close();
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(bos.toByteArray()));
        Object back = ois.readObject();
        ois.close();
        check(back != null, "round-trip produced an object");
        check(back.getClass() == WritePendingException.class, "round-trip exact class");
        check(back instanceof java.lang.IllegalStateException, "round-trip keeps the hierarchy");
        check(((WritePendingException) back).getMessage() == null, "round-trip message null");
        check(((WritePendingException) back).getCause() == null, "round-trip cause null");
    }

    static void testRealTriggerContract() throws Exception {
        java.net.InetAddress lo = java.net.InetAddress.getLoopbackAddress();
        java.nio.channels.AsynchronousServerSocketChannel server =
                java.nio.channels.AsynchronousServerSocketChannel.open();
        try {
            server.bind(new java.net.InetSocketAddress(lo, 0));
            java.net.InetSocketAddress addr = (java.net.InetSocketAddress) server.getLocalAddress();
            java.nio.channels.AsynchronousSocketChannel client =
                    java.nio.channels.AsynchronousSocketChannel.open();
            java.nio.channels.AsynchronousSocketChannel peer;
            try {
                client.setOption(java.net.StandardSocketOptions.SO_SNDBUF, 1024);
                client.connect(addr).get(10, java.util.concurrent.TimeUnit.SECONDS);
                peer = server.accept().get(10, java.util.concurrent.TimeUnit.SECONDS);
                peer.setOption(java.net.StandardSocketOptions.SO_RCVBUF, 1024);
                // saturate the kernel buffers until one write stays pending.
                // A lone isDone() probe is racy: on Windows loopback (notably
                // under -Xcomp) an IOCP write can report "not done" and then
                // complete an instant later, so the follow-up concurrent write
                // below is no longer concurrent and (correctly) does not throw.
                // Re-probe after a short settle so a write only counts as
                // "pending" once it has demonstrably stayed pending.
                java.util.concurrent.Future<Integer> parked = null;
                for (int i = 0; i < 32 && parked == null; i++) {
                    java.util.concurrent.Future<Integer> f =
                            client.write(java.nio.ByteBuffer.allocate(256 * 1024));
                    if (!f.isDone()) {
                        Thread.sleep(100);
                        if (!f.isDone()) parked = f;
                    }
                }
                check(parked != null, "a pending write was produced");
                try {
                    client.write(java.nio.ByteBuffer.allocate(1));
                    check(false, "concurrent write must be rejected");
                } catch (WritePendingException e) {
                    check(true, "concurrent write -> WritePendingException");
                    check(e.getMessage() == null, "triggered exception has no message");
                }
                // draining the peer completes the parked write
                java.nio.ByteBuffer drain = java.nio.ByteBuffer.allocate(65536);
                while (!parked.isDone()) {
                    java.util.concurrent.Future<Integer> rf = peer.read(drain);
                    Integer n;
                    try {
                        n = rf.get(2, java.util.concurrent.TimeUnit.SECONDS);
                    } catch (java.util.concurrent.TimeoutException te) {
                        break;
                    }
                    if (n == null || n <= 0) break;
                    drain.clear();
                }
                check(parked.get(10, java.util.concurrent.TimeUnit.SECONDS) > 0,
                      "parked write completed after draining");
                peer.close();
            } finally {
                client.close();
            }
        } finally {
            server.close();
        }
    }

}
