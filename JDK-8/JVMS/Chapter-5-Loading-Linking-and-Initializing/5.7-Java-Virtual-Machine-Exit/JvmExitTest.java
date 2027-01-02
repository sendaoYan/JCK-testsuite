/*
 * @test
 * @summary JVMS 5.7: the Java Virtual Machine exits when Runtime.exit,
 *          System.exit or Runtime.halt is invoked and the operation is
 *          permitted by the security manager.  Child JVMs verify: System.exit
 *          and Runtime.exit terminate with the given status and run shutdown
 *          hooks; Runtime.halt terminates with its status without running
 *          shutdown hooks; a security manager denying checkExit makes both
 *          exit and halt throw SecurityException and the JVM stays alive.
 * @run main JvmExitTest
 */

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;

public class JvmExitTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static void installHook(final String marker) {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                try {
                    FileOutputStream out = new FileOutputStream(marker);
                    out.write("HOOK".getBytes("UTF-8"));
                    out.close();
                } catch (Exception e) {
                    // ignore
                }
            }
        });
    }

    static class DenyExitSecurityManager extends SecurityManager {
        public void checkExit(int status) {
            throw new SecurityException("denied:" + status);
        }
        public void checkPermission(Permission perm) { }
    }

    public static void main(String[] args) throws Exception {
        if (args.length >= 2) {
            String mode = args[0];
            String marker = args[1];
            if ("exit".equals(mode)) {
                installHook(marker);
                System.exit(3);
                System.out.println("AFTER_EXIT");
            } else if ("runtime_exit".equals(mode)) {
                installHook(marker);
                Runtime.getRuntime().exit(5);
                System.out.println("AFTER_EXIT");
            } else if ("halt".equals(mode)) {
                installHook(marker);
                Runtime.getRuntime().halt(4);
                System.out.println("AFTER_HALT");
            } else if ("exit_denied".equals(mode)) {
                System.setSecurityManager(new DenyExitSecurityManager());
                try {
                    System.exit(3);
                } catch (SecurityException e) {
                    System.out.println("CAUGHT:" + e.getMessage());
                }
                System.out.println("STILL_ALIVE");
            } else if ("halt_denied".equals(mode)) {
                System.setSecurityManager(new DenyExitSecurityManager());
                try {
                    Runtime.getRuntime().halt(4);
                } catch (SecurityException e) {
                    System.out.println("CAUGHT:" + e.getMessage());
                }
                System.out.println("STILL_ALIVE");
            }
            return;
        }

        String marker = File.createTempFile("jvmexit", ".tmp").getAbsolutePath();
        new File(marker).delete();

        Result r1 = run("exit", marker);
        check(r1.code == 3, "System.exit(3) exit code 3, got " + r1.code);
        check(!r1.out.contains("AFTER_EXIT"), "code after System.exit not executed");
        check(new File(marker).exists(), "shutdown hook ran on System.exit");
        new File(marker).delete();

        Result r2 = run("runtime_exit", marker);
        check(r2.code == 5, "Runtime.exit(5) exit code 5, got " + r2.code);
        check(!r2.out.contains("AFTER_EXIT"), "code after Runtime.exit not executed");
        check(new File(marker).exists(), "shutdown hook ran on Runtime.exit");
        new File(marker).delete();

        Result r3 = run("halt", marker);
        check(r3.code == 4, "Runtime.halt(4) exit code 4, got " + r3.code);
        check(!r3.out.contains("AFTER_HALT"), "code after Runtime.halt not executed");
        check(!new File(marker).exists(), "shutdown hook did not run on Runtime.halt");
        new File(marker).delete();

        Result r4 = run("exit_denied", marker);
        check(r4.code == 0, "denied System.exit child exits normally, got " + r4.code);
        check(r4.out.contains("CAUGHT:denied:3"), "checkExit SecurityException caught: " + r4.out);
        check(r4.out.contains("STILL_ALIVE"), "JVM alive after denied System.exit");

        Result r5 = run("halt_denied", marker);
        check(r5.code == 0, "denied Runtime.halt child exits normally, got " + r5.code);
        check(r5.out.contains("CAUGHT:denied:4"), "checkExit SecurityException caught on halt: " + r5.out);
        check(r5.out.contains("STILL_ALIVE"), "JVM alive after denied Runtime.halt");
        new File(marker).delete();

        System.out.println("PASS (" + passed + " assertions)");
    }

    static class Result { int code; String out; }

    static Result run(String mode, String marker) throws Exception {
        String java = System.getProperty("java.home") + "/bin/java";
        List<String> cmd = new ArrayList<String>();
        cmd.add(java);
        cmd.add("-cp");
        cmd.add(System.getProperty("test.class.path"));
        cmd.add("JvmExitTest");
        cmd.add(mode);
        cmd.add(marker);
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        InputStream in = p.getInputStream();
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) != -1) o.write(buf, 0, n);
        Result r = new Result();
        r.code = p.waitFor();
        r.out = o.toString("UTF-8");
        return r;
    }
}
