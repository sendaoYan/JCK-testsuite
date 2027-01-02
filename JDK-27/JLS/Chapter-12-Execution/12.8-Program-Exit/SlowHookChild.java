import java.io.File;
import java.nio.file.Files;

public class SlowHookChild {
    public static void main(String[] args) throws Exception {
        File out = new File(args[0]);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                Thread.sleep(1500);
                Files.write(out.toPath(), "hook-finished".getBytes());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }));
        // main returns immediately; program exit must wait for the hook.
    }
}
