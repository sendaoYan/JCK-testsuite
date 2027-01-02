import java.io.File;
import java.io.FileWriter;

public class ExitChild {
    public static void main(String[] args) throws Exception {
        File started = new File(args[0]);
        File hookRan = new File(args[1]);
        Thread nonDaemon = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(60000);
                } catch (InterruptedException e) {
                    // exit
                }
            }
        });
        nonDaemon.setDaemon(false);
        nonDaemon.start();
        FileWriter w = new FileWriter(started);
        w.write("started");
        w.close();
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                try {
                    FileWriter w2 = new FileWriter(hookRan);
                    w2.write("hook-ran");
                    w2.close();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }));
        System.exit(0);
    }
}
