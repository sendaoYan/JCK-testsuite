/*
 * @test
 * @summary JVMS 4.10.2: a class file of version 49.0 must be verified by type
 *          inference; a version 50.0 class may fail over to type inference when
 *          type checking fails, and HotSpot does so by default
 *          (-XX:+FailOverToOldVerifier) but not with
 *          -XX:-FailOverToOldVerifier; version 51.0 has no failover.  A child
 *          JVM checks a branch-without-StackMapTable class at versions 49/50/51
 *          and a version 50 jsr class for consistency.
 * @compile ClassFileBuilder.java
 * @compile JsrV50Failover.jasm
 * @run main Version50FailoverTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class Version50FailoverTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(Version50FailoverTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    // Class with a branch and no StackMapTable: 0: iload_0; ifeq 6; iconst_1;
    // ireturn; 6: iconst_2; ireturn.
    static byte[] build(String name, int major) {
        ClassFileBuilder b = new ClassFileBuilder(name, major);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "(I)I")
         .codeBytes(1, 1, new byte[] {
             0x1a,
             (byte) 0x99, 0x00, 0x05,
             0x04, (byte) 0xac,
             0x05, (byte) 0xac
         });
        return b.build();
    }

    static String probe() {
        StringBuilder sb = new StringBuilder();
        String[] names = { "ProbeV49", "ProbeV50", "ProbeV51" };
        int[] majors = { 49, 50, 51 };
        for (int i = 0; i < names.length; i++) {
            String status;
            try {
                DefLoader l = new DefLoader();
                l.def(names[i], build(names[i], majors[i]));
                Class<?> c = Class.forName(names[i], true, l);
                Object r = c.getMethod("m", int.class).invoke(null, 1);
                status = "OK:" + r;
            } catch (VerifyError e) {
                status = "VerifyError";
            } catch (Throwable t) {
                status = t.getClass().getName();
            }
            sb.append(names[i]).append('=').append(status).append('\n');
        }
        String jsrStatus;
        try {
            Class<?> j = Class.forName("JsrV50Failover");
            Object r = j.getMethod("run").invoke(null);
            jsrStatus = "OK:" + r;
        } catch (VerifyError e) {
            jsrStatus = "VerifyError";
        } catch (Throwable t) {
            jsrStatus = t.getClass().getName();
        }
        sb.append("JsrV50Failover=").append(jsrStatus);
        return sb.toString();
    }

    static String runChild(boolean failoverOff) throws Exception {
        String java = System.getProperty("java.home") + "/bin/java";
        java.util.List<String> cmd = new java.util.ArrayList<String>();
        cmd.add(java);
        if (failoverOff) cmd.add("-XX:-FailOverToOldVerifier");
        cmd.add("-cp");
        cmd.add(System.getProperty("test.class.path"));
        cmd.add("Version50FailoverTest");
        cmd.add("probe");
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = p.getInputStream().read(buf)) != -1) out.write(buf, 0, n);
        int rc = p.waitFor();
        String s = out.toString("UTF-8");
        if (rc != 0) throw new AssertionError("child exit " + rc + ": " + s);
        return s;
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "probe".equals(args[0])) {
            System.out.println(probe());
            return;
        }
        String def = runChild(false);
        check(def.contains("ProbeV49=OK:1"), "v49 verified by inference: " + def);
        check(def.contains("ProbeV50=OK:1"), "v50 fails over to inference by default: " + def);
        check(def.contains("ProbeV51=VerifyError"), "v51 missing frames rejected: " + def);
        check(def.contains("JsrV50Failover=OK:7"), "v50 jsr fails over by default: " + def);

        String off = runChild(true);
        check(off.contains("ProbeV49=OK:1"), "v49 still accepted with failover off: " + off);
        check(off.contains("ProbeV50=VerifyError"),
                "v50 rejected when -XX:-FailOverToOldVerifier: " + off);
        check(off.contains("ProbeV51=VerifyError"), "v51 rejected with failover off: " + off);
        check(off.contains("JsrV50Failover=VerifyError"),
                "v50 jsr rejected when failover off (consistent): " + off);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
