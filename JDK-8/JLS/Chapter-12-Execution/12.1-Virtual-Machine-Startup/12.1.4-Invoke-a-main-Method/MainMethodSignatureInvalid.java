/*
 * @test
 * @summary JLS 12.1.4 (Java SE 8): the main method must be declared public, static, and
 *          void with a single formal parameter whose type is array of String (String[]
 *          or String...). The launcher rejects a main method that violates any of these
 *          requirements. (Launcher diagnostic wording is JDK-specific; the assertions
 *          check the observable rejection: non-zero exit and a 'Main method' message.)
 * @modules jdk.compiler
 * @run main MainMethodSignatureInvalid
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainMethodSignatureInvalid {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        String cp = System.getProperty("java.class.path");
        String valid = runChild("-cp", cp, "MainValid");
        check(valid.startsWith("exit=0"), "valid String... main runs: " + valid);
        check(valid.contains("RAN"), "valid main body executed: " + valid);

        String[] invalid = {
            "MainNotPublic", "MainNotStatic", "MainNotVoid", "MainWrongParam", "MainObjectArray"
        };
        for (String name : invalid) {
            String out = runChild("-cp", cp, name);
            check(!out.startsWith("exit=0"), name + " must be rejected with non-zero exit: " + out);
            check(out.contains("Main method"), name + " launcher reports a main method problem: " + out);
        }
        String notPublic = runChild("-cp", cp, "MainNotPublic");
        check(notPublic.contains("Main method not found"), "non-public main rejected: " + notPublic);
        String notStatic = runChild("-cp", cp, "MainNotStatic");
        check(notStatic.contains("Main method is not static"), "non-static main rejected: " + notStatic);
        String notVoid = runChild("-cp", cp, "MainNotVoid");
        check(notVoid.contains("must return a value of type void"), "non-void main rejected: " + notVoid);
        String wrongParam = runChild("-cp", cp, "MainWrongParam");
        check(wrongParam.contains("Main method not found"), "non-String[] main rejected: " + wrongParam);
        String objectArray = runChild("-cp", cp, "MainObjectArray");
        check(objectArray.contains("Main method not found"), "Object[] main rejected: " + objectArray);
        System.out.println("PASS (" + passed + " assertions)");
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
    static String javapBin() { return jdkHome() + "/bin/javap"; }
    static void write(Path d, String name, String content) throws IOException {
        Path p = d.resolve(name);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes("UTF-8"));
    }
    static void javac(Path d, String... files) throws Exception {
        String[] c = new String[files.length + 5];
        c[0] = javacBin(); c[1] = "-cp"; c[2] = "."; c[3] = "-d"; c[4] = ".";
        System.arraycopy(files, 0, c, 5, files.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static void javacArgs(Path d, String... args) throws Exception {
        String[] c = new String[args.length + 1];
        c[0] = javacBin();
        System.arraycopy(args, 0, c, 1, args.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        // Keep stdout separate from stderr: the launcher writes
        // "Picked up JAVA_TOOL_OPTIONS: ..." (and other JVM notices) to
        // stderr, which would otherwise satisfy loose contains("1"/"2"/"5")
        // assertions and make them tautological. Assert on stdout only, and
        // drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so child behaviour is the same
        // on every host regardless of the caller's environment.
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        // Drain stdout and stderr concurrently so neither pipe can fill up and
        // deadlock the child; then wait with a hard bound and kill on timeout.
        final java.io.InputStream outIn = p.getInputStream();
        final java.io.InputStream errIn = p.getErrorStream();
        final StringBuilder outBuf = new StringBuilder();
        final StringBuilder errBuf = new StringBuilder();
        Thread outT = new Thread(new Runnable() {
            public void run() {
                try { outBuf.append(readAll(outIn)); } catch (IOException ignore) { }
            }
        });
        Thread errT = new Thread(new Runnable() {
            public void run() {
                try { errBuf.append(readAll(errIn)); } catch (IOException ignore) { }
            }
        });
        outT.start();
        errT.start();
        boolean finished = p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 30s: "
                    + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        String out = outBuf.toString();
        String err = errBuf.toString();
        int exit = p.exitValue();
        return exit == 0 ? "exit=" + exit + "\n" + out
                         : "exit=" + exit + "\n" + out + "\n" + err;
    }
    static String readAll(java.io.InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }


    static String runChild(String... args) throws Exception {
        String[] cmd = new String[args.length + 1];
        cmd[0] = javaBin();
        System.arraycopy(args, 0, cmd, 1, args.length);
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[4096];
        int n;
        java.io.InputStream in = p.getInputStream();
        while ((n = in.read(buf)) != -1) sb.append(new String(buf, 0, n, "UTF-8"));
        if (!p.waitFor(15, java.util.concurrent.TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("child timed out: " + java.util.Arrays.toString(cmd));
        }
        return "exit=" + p.exitValue() + "\n" + sb;
    }
}

class MainNotPublic {
    static void main(String[] args) { System.out.println("RAN"); }
}
class MainNotStatic {
    public void main(String[] args) { System.out.println("RAN"); }
}
class MainNotVoid {
    public static int main(String[] args) { System.out.println("RAN"); return 0; }
}
class MainWrongParam {
    public static void main(String arg) { System.out.println("RAN"); }
}
class MainObjectArray {
    public static void main(Object[] args) { System.out.println("RAN"); }
}
class MainValid {
    public static void main(String... args) { System.out.println("RAN"); }
}
