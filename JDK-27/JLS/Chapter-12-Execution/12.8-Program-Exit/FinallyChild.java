import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.CountDownLatch;

public class FinallyChild {
    static final CountDownLatch entered = new CountDownLatch(1);

    public static void main(String[] args) throws Exception {
        File out = new File(args[0]);
        Thread t = new Thread(() -> {
            try {
                entered.countDown();
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                // ignore
            } finally {
                try {
                    Files.write(out.toPath(), "finally-ran".getBytes());
                } catch (Exception ignore) {
                }
            }
        });
        t.start();
        entered.await();
        Thread.sleep(500);
        System.exit(0);
    }
}
