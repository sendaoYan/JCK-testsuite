import java.io.File;
import java.nio.file.Files;

public class HaltHookChild {
    public static void main(String[] args) throws Exception {
        File out = new File(args[0]);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                Files.write(out.toPath(), "start".getBytes());
                Thread.sleep(5000);
                Files.write(out.toPath(), "start-end".getBytes());
            } catch (Exception ignore) {
            }
        }));
        Thread halter = new Thread(() -> {
            try {
                long deadline = System.nanoTime() + 5_000_000_000L;
                while (!out.exists() && System.nanoTime() < deadline) {
                    Thread.sleep(20);
                }
                Thread.sleep(500);
                Runtime.getRuntime().halt(0);
            } catch (Exception ignore) {
            }
        });
        halter.setDaemon(true);
        halter.start();
        System.exit(0);
    }
}
