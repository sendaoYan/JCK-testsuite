/*
 * @test
 * @summary JLS 12.3.1: a verification error is reported as a VerifyError, a
 *          subclass of LinkageError. Exercises an actual VerifyError caused by
 *          changing a class's direct superclass so a pre-existing binary's
 *          method invocation no longer type-checks.
 * @modules jdk.compiler
 * @run main VerifyErrorIsLinkageError
 */

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class VerifyErrorIsLinkageError {
    public static void main(String[] args) throws Exception {
        if (!LinkageError.class.isAssignableFrom(VerifyError.class))
            throw new AssertionError("VerifyError is not a LinkageError");

        Path dir = Files.createTempDirectory("jls1231-verify");
        try {
            write(dir, "Hyper.java", "public class Hyper { char h = 'h'; }");
            write(dir, "Super.java", "public class Super extends Hyper { char s = 's'; }");
            write(dir, "Test.java",
                    "public class Test {"
                    + " public static void printH(Hyper h) { System.out.println(h.h); }"
                    + " public static void main(String[] a) { printH(new Super()); } }");
            compile(dir, "Hyper.java", "Super.java", "Test.java");

            // New Super is no longer a subclass of Hyper.
            write(dir, "Super.java", "public class Super { char s = 's'; }");
            compile(dir, "Super.java");

            try (URLClassLoader cl = new URLClassLoader(
                    new URL[] { dir.toUri().toURL() }, null)) {
                try {
                    Class<?> test = Class.forName("Test", true, cl);
                    test.getMethod("main", String[].class)
                        .invoke(null, (Object) new String[0]);
                    throw new AssertionError("expected VerifyError");
                } catch (VerifyError expected) {
                    // expected
                } catch (java.lang.reflect.InvocationTargetException e) {
                    if (!(e.getCause() instanceof VerifyError))
                        throw new AssertionError("expected VerifyError, got " + e.getCause(), e);
                }
            }
        } finally {
            deleteRecursively(dir);
        }

        System.out.println("PASS");
    }

    static void compile(Path dir, String... files) throws Exception {
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        if (jc == null) throw new AssertionError("no system Java compiler");
        String[] cmd = new String[files.length + 2];
        cmd[0] = "-d";
        cmd[1] = dir.toString();
        for (int i = 0; i < files.length; i++)
            cmd[i + 2] = dir.resolve(files[i]).toString();
        int rc = jc.run(null, null, null, cmd);
        if (rc != 0) throw new AssertionError("javac failed: rc=" + rc);
    }

    static void write(Path dir, String name, String content) throws Exception {
        Files.write(dir.resolve(name), content.getBytes("UTF-8"));
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
