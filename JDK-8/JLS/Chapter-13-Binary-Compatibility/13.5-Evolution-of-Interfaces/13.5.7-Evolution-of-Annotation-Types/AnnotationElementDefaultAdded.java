/*
 * @test
 * @summary JLS 13.5.7 (Java SE 8): annotation types behave like interfaces;
 *          adding or removing elements is analogous to adding or removing
 *          methods and does not break pre-existing binaries, while reflective
 *          behavior changes as specified by the annotation APIs; adding or
 *          removing annotations has no effect on linkage.
 * @modules jdk.compiler
 * @run main AnnotationElementDefaultAdded
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class AnnotationElementDefaultAdded {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls1357-aeda");
        try {
            String retention = "import java.lang.annotation.Retention; import java.lang.annotation.RetentionPolicy; @Retention(RetentionPolicy.RUNTIME) ";
            // 1. Baseline: annotation with a required element; old binary stores
            //    the explicitly supplied value "x".
            write(d, "A.java", retention + "@interface A { String value(); }");
            write(d, "Use.java", "@A(\"x\") class Use { }");
            write(d, "Client.java", "public class Client { public static void main(String[] a){ System.out.println(Use.class.getAnnotation(A.class).value()); } }");
            javac(d, "A.java", "Use.java", "Client.java");
            String out = run(d, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "baseline client exits normally");
            check(out.contains("\nx\n"), "baseline explicit value is x");

            // 2. Adding a default value: pre-existing binary still sees its
            //    stored x; a newly compiled use of @A without an explicit value
            //    observes the new default through reflection.
            write(d, "A.java", retention + "@interface A { String value() default \"d\"; }");
            javac(d, "A.java");
            out = run(d, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "old client exits normally after default added");
            check(out.contains("\nx\n"), "old binary still sees stored x after default added");
            write(d, "UseDefault.java", "@A class UseDefault { }");
            write(d, "ClientDefault.java", "public class ClientDefault { public static void main(String[] a){ System.out.println(UseDefault.class.getAnnotation(A.class).value()); } }");
            javac(d, "UseDefault.java", "ClientDefault.java");
            out = run(d, javaBin(), "-cp", ".", "ClientDefault");
            check(out.startsWith("exit=0"), "client of defaulted element exits normally");
            check(out.contains("\nd\n"), "new default value visible via reflection");

            // 3. Adding a required element: pre-existing binaries still link;
            //    reflective access to the added element on an old annotation
            //    throws IncompleteAnnotationException (no default, no stored value).
            write(d, "A.java", retention + "@interface A { String value() default \"d\"; String extra(); }");
            javac(d, "A.java");
            out = run(d, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "old binary links after required element added");
            check(out.contains("\nx\n"), "old binary still sees x after required element added");
            write(d, "ClientExtra.java", "public class ClientExtra { public static void main(String[] a){ try { Use.class.getAnnotation(A.class).extra(); System.out.println(\"NO_EXCEPTION\"); } catch (java.lang.annotation.IncompleteAnnotationException e) { System.out.println(\"INCOMPLETE\"); } } }");
            javac(d, "ClientExtra.java");
            out = run(d, javaBin(), "-cp", ".", "ClientExtra");
            check(out.contains("\nINCOMPLETE\n"), "missing new element reported via IncompleteAnnotationException");

            // 4. Deleting a default value: old binaries still link; accessing
            //    the element on a binary that relied on the removed default
            //    throws IncompleteAnnotationException.
            write(d, "A.java", retention + "@interface A { String value(); }");
            javac(d, "A.java");
            out = run(d, javaBin(), "-cp", ".", "Client");
            check(out.startsWith("exit=0"), "old binary links after default deleted");
            check(out.contains("\nx\n"), "explicit value survives default deletion");
            out = run(d, javaBin(), "-cp", ".", "ClientDefault");
            check(out.contains("IncompleteAnnotationException"), "removed default yields IncompleteAnnotationException");

            // 5. Adding or removing annotations has no effect on correct linkage
            //    of pre-existing binaries.
            write(d, "Marked.java", "@A(\"m\") class Marked { }");
            write(d, "ClientMarked.java", "public class ClientMarked { public static void main(String[] a){ new Marked(); System.out.println(\"ok\"); } }");
            javac(d, "Marked.java", "ClientMarked.java");
            out = run(d, javaBin(), "-cp", ".", "ClientMarked");
            check(out.startsWith("exit=0"), "annotated class links");
            check(out.contains("\nok\n"), "annotated class runs");
            write(d, "Marked.java", "class Marked { }");
            javac(d, "Marked.java");
            out = run(d, javaBin(), "-cp", ".", "ClientMarked");
            check(out.startsWith("exit=0"), "old binary links after annotation removed");
            check(out.contains("\nok\n"), "old binary runs after annotation removed");

            System.out.println("PASS (" + passed + " assertions)");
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
}
