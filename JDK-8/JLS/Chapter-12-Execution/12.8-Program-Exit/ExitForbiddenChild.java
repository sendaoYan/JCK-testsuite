import java.io.File;
import java.io.FileWriter;
import java.security.Permission;

public class ExitForbiddenChild {
    public static void main(String[] args) throws Exception {
        File survived = new File(args[0]);
        System.setSecurityManager(new SecurityManager() {
            public void checkExit(int status) {
                throw new SecurityException("exit forbidden by security manager");
            }
            public void checkPermission(Permission perm) { }
            public void checkPermission(Permission perm, Object context) { }
        });
        boolean forbidden = false;
        try {
            System.exit(1);
        } catch (SecurityException expected) {
            forbidden = true;
        }
        if (!forbidden) throw new AssertionError("System.exit was not forbidden");
        FileWriter w = new FileWriter(survived);
        w.write("survived");
        w.close();
        System.out.println("SURVIVED");
    }
}
