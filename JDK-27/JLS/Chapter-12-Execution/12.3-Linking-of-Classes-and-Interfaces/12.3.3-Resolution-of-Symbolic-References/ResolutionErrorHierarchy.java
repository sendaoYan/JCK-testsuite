/*
 * @test
 * @summary JLS 12.3.3: a resolution error is reported as an
 *          IncompatibleClassChangeError subclass (IllegalAccessError,
 *          InstantiationError, NoSuchFieldError, NoSuchMethodError). Exercises
 *          an actual NoSuchMethodError: an interface method is deleted and a
 *          pre-existing binary invokes it.
 * @modules jdk.compiler
 * @run main ResolutionErrorHierarchy
 */

import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ResolutionErrorHierarchy {
    public static void main(String[] args) throws Exception {
        if (!LinkageError.class.isAssignableFrom(IncompatibleClassChangeError.class))
            throw new AssertionError("IncompatibleClassChangeError");
        if (!IncompatibleClassChangeError.class.isAssignableFrom(IllegalAccessError.class))
            throw new AssertionError("IllegalAccessError");
        if (!IncompatibleClassChangeError.class.isAssignableFrom(InstantiationError.class))
            throw new AssertionError("InstantiationError");
        if (!IncompatibleClassChangeError.class.isAssignableFrom(NoSuchFieldError.class))
            throw new AssertionError("NoSuchFieldError");
        if (!IncompatibleClassChangeError.class.isAssignableFrom(NoSuchMethodError.class))
            throw new AssertionError("NoSuchMethodError");
        if (!LinkageError.class.isAssignableFrom(UnsatisfiedLinkError.class))
            throw new AssertionError("UnsatisfiedLinkError");

        // Actual resolution failure: delete interface method m(), then run the
        // pre-existing binary that invokes it.
        Path dir = Files.createTempDirectory("jls1233-resolve");
        try {
            write(dir, "I.java", "interface I { int m(); }");
            write(dir, "C.java", "class C implements I { public int m() { return 1; } }");
            write(dir, "Client.java",
                    "public class Client { public static void main(String[] a) {"
                    + " I i = new C(); System.out.println(i.m()); } }");
            compile(dir, "I.java", "C.java", "Client.java");

            write(dir, "I.java", "interface I { }");
            compile(dir, "I.java");

            try (URLClassLoader cl = new URLClassLoader(
                    new URL[] { dir.toUri().toURL() }, null)) {
                Class<?> client = Class.forName("Client", true, cl);
                try {
                    client.getMethod("main", String[].class)
                          .invoke(null, (Object) new String[0]);
                    throw new AssertionError("expected NoSuchMethodError");
                } catch (InvocationTargetException e) {
                    if (!(e.getCause() instanceof NoSuchMethodError))
                        throw new AssertionError("expected NoSuchMethodError, got "
                                + e.getCause(), e);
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
