/*
 * @test
 * @summary JLS 13.4.2.1: adding a class to the set of permitted direct subclasses of a
 *          sealed class does not break compatibility with pre-existing binaries
 *          (an exhaustive switch still links), but execution of the exhaustive
 *          switch can fail with MatchException when it encounters an instance of
 *          the newly permitted subclass not known at compile time.
 * @modules jdk.compiler
 * @run main SealedPermitAddedExhaustiveSwitchMatchException
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class SealedPermitAddedExhaustiveSwitchMatchException {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls13421-spa");
        try {
            write(d, "Shape.java", "public sealed interface Shape permits Circle, Square { }");
            write(d, "Circle.java", "public final class Circle implements Shape { }");
            write(d, "Square.java", "public final class Square implements Shape { }");
            write(d, "Use.java",
                    "public class Use {\n"
                    + "    public static int area(Shape s) {\n"
                    + "        return switch (s) {\n"
                    + "            case Circle c -> 1;\n"
                    + "            case Square q -> 2;\n"
                    + "        };\n"
                    + "    }\n"
                    + "    public static void main(String[] a) { System.out.println(area(new Circle())); }\n"
                    + "}");
            javac(d, "Shape.java", "Circle.java", "Square.java", "Use.java");
            String before = run(d, javaBin(), "-cp", ".", "Use");
            check(before.equals("exit=0\n1\n"), "before: exhaustive switch runs: " + before);

            // Add Triangle to the permitted direct subclasses; recompile only
            // Shape and Triangle, leaving Use.class pre-existing.
            write(d, "Shape.java",
                    "public sealed interface Shape permits Circle, Square, Triangle { }");
            write(d, "Triangle.java", "public final class Triangle implements Shape { }");
            javac(d, "Shape.java", "Triangle.java");

            // The pre-existing exhaustive switch still links and runs for the
            // old permitted subclasses.
            String old = run(d, javaBin(), "-cp", ".", "Use");
            check(old.equals("exit=0\n1\n"), "after permit added: old exhaustive switch still runs: " + old);

            // A binary compiled after the change passes an instance of the new
            // permitted subclass to the pre-existing exhaustive switch.
            write(d, "Driver.java",
                    "public class Driver { public static void main(String[] a) {"
                    + " System.out.println(Use.area(new Triangle())); } }");
            javac(d, "Driver.java");
            String after = run(d, javaBin(), "-cp", ".", "Driver");
            check(!after.startsWith("exit=0"), "exhaustive switch on new subclass must fail: " + after);
            check(after.contains("java.lang.MatchException"),
                    "expected MatchException: " + after);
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
