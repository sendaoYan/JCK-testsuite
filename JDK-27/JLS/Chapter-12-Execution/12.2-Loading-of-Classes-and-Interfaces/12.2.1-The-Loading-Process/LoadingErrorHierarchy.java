/*
 * @test
 * @summary JLS 12.2.1: a loading error is reported as a subclass of LinkageError
 *          (ClassCircularityError, ClassFormatError, NoClassDefFoundError) at
 *          any point that uses the requested class. Exercises the actual error
 *          triggers for a malformed class file (ClassFormatError) and for a
 *          missing class definition (NoClassDefFoundError).
 * @modules jdk.compiler
 * @run main LoadingErrorHierarchy
 */

import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class LoadingErrorHierarchy {
    static class BadLoader extends ClassLoader {
        Class<?> define(byte[] bytes) {
            return defineClass("Bad", bytes, 0, bytes.length);
        }
    }

    public static void main(String[] args) throws Exception {
        // Class hierarchy facts of the errors named by JLS 12.2.1.
        if (!LinkageError.class.isAssignableFrom(ClassCircularityError.class))
            throw new AssertionError("ClassCircularityError");
        if (!LinkageError.class.isAssignableFrom(ClassFormatError.class))
            throw new AssertionError("ClassFormatError");
        if (!LinkageError.class.isAssignableFrom(NoClassDefFoundError.class))
            throw new AssertionError("NoClassDefFoundError");

        // ClassFormatError: malformed binary data.
        try {
            new BadLoader().define(new byte[] { 1, 2, 3, 4 });
            throw new AssertionError("expected ClassFormatError");
        } catch (ClassFormatError expected) {
            // expected
        }

        // NoClassDefFoundError: A's bytecode references B, but B.class is
        // missing when the pre-existing binary A is used.
        Path dir = Files.createTempDirectory("jls1221-loading");
        try {
            write(dir, "A.java",
                    "public class A { public static void main(String[] x) { new B(); } }");
            write(dir, "B.java", "public class B { }");
            JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
            if (jc == null) throw new AssertionError("no system Java compiler");
            int rc = jc.run(null, null, null,
                    "-d", dir.toString(),
                    dir.resolve("A.java").toString(),
                    dir.resolve("B.java").toString());
            if (rc != 0) throw new AssertionError("javac failed: rc=" + rc);
            Files.delete(dir.resolve("B.class"));

            try (URLClassLoader cl = new URLClassLoader(
                    new URL[] { dir.toUri().toURL() }, null)) {
                Class<?> a = Class.forName("A", true, cl);
                try {
                    a.getMethod("main", String[].class)
                     .invoke(null, (Object) new String[0]);
                    throw new AssertionError("expected NoClassDefFoundError");
                } catch (InvocationTargetException e) {
                    if (!(e.getCause() instanceof NoClassDefFoundError))
                        throw new AssertionError("expected NoClassDefFoundError, got "
                                + e.getCause(), e);
                }
            }
        } finally {
            deleteRecursively(dir);
        }

        System.out.println("PASS");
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
