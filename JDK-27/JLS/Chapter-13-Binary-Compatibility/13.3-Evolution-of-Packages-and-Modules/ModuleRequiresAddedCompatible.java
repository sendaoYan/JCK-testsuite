/*
 * @test
 * @summary JLS 13.3: adding a requires directive to a module declaration, or adding the
 *          transitive (or static) modifier to a requires directive, does not
 *          break compatibility with pre-existing binaries.
 * @modules jdk.compiler
 * @run main ModuleRequiresAddedCompatible
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModuleRequiresAddedCompatible {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls133-mra");
        try {
            write(d, "q/module-info.java", "module q { exports qq; }");
            write(d, "q/qq/Q.java", "package qq; public class Q { }");
            javacArgs(d, "-d", "outq", "q/module-info.java", "q/qq/Q.java");

            write(d, "m/module-info.java", "module m { exports p; }");
            write(d, "m/p/C.java",
                    "package p; public class C { public static String m() { return \"m\"; } }");
            write(d, "c/module-info.java", "module c { requires m; }");
            write(d, "c/cpkg/Client.java",
                    "package cpkg; public class Client { public static void main(String[] a) {"
                    + " System.out.println(p.C.m()); } }");
            javacArgs(d, "-p", "outq", "-d", "outm", "m/module-info.java", "m/p/C.java");
            javacArgs(d, "-p", "outm", "-d", "outc", "c/module-info.java", "c/cpkg/Client.java");
            String mp = "outm" + java.io.File.pathSeparator + "outq" + java.io.File.pathSeparator + "outc";
            String before = run(d, javaBin(), "-p", mp, "-m", "c/cpkg.Client");
            check(before.equals("exit=0\nm\n"), "before: pre-existing module c runs: " + before);

            // Add a requires directive; recompile only module m.
            write(d, "m/module-info.java", "module m { exports p; requires q; }");
            javacArgs(d, "-p", "outq", "-d", "outm", "m/module-info.java", "m/p/C.java");
            String added = run(d, javaBin(), "-p", mp, "-m", "c/cpkg.Client");
            check(added.equals("exit=0\nm\n"), "after adding requires q: " + added);

            // Add the transitive modifier to the requires directive.
            write(d, "m/module-info.java", "module m { exports p; requires transitive q; }");
            javacArgs(d, "-p", "outq", "-d", "outm", "m/module-info.java", "m/p/C.java");
            String transitive = run(d, javaBin(), "-p", mp, "-m", "c/cpkg.Client");
            check(transitive.equals("exit=0\nm\n"), "after adding transitive: " + transitive);

            // Add a requires static directive.
            write(d, "m/module-info.java", "module m { exports p; requires static q; }");
            javacArgs(d, "-p", "outq", "-d", "outm", "m/module-info.java", "m/p/C.java");
            String stat = run(d, javaBin(), "-p", mp, "-m", "c/cpkg.Client");
            check(stat.equals("exit=0\nm\n"), "after adding requires static q: " + stat);
        } finally {
            deleteRecursively(d);
        }
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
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
        // Keep stdout separate from stderr: launcher notices on stderr must not
        // satisfy stdout assertions; drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so
        // child behaviour is host-independent.
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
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
        boolean finished = p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 60s: "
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
}
