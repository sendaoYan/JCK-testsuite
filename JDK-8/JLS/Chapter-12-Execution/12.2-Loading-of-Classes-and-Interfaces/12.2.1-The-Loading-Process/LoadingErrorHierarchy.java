/*
 * @test
 * @summary JLS 12.2.1 (Java SE 8): if an error occurs during loading, an instance
 *          of one of the LinkageError subclasses ClassCircularityError,
 *          ClassFormatError, or NoClassDefFoundError is thrown at a point in the
 *          program that uses the type.
 * @compile LoadingErrorHierarchy.java LoadingCircularityProbe.jasm
 * @run main LoadingErrorHierarchy
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class LoadingErrorHierarchy {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static class Present {
        public static int value() { return 7; }
    }

    public static class UsesPresent {
        public static int run() { return Present.value(); }
    }

    static byte[] classBytes(String name) throws IOException {
        InputStream in = LoadingErrorHierarchy.class.getResourceAsStream(name);
        if (in == null) throw new AssertionError(name + " resource not found");
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }

    public static void main(String[] args) throws Exception {
        // Hierarchy facts stated by JLS 12.2.1.
        check(LinkageError.class.isAssignableFrom(ClassCircularityError.class), "ClassCircularityError");
        check(LinkageError.class.isAssignableFrom(ClassFormatError.class), "ClassFormatError");
        check(LinkageError.class.isAssignableFrom(NoClassDefFoundError.class), "NoClassDefFoundError");

        // ClassCircularityError: a class that is its own superclass.
        boolean circular = false;
        try {
            Class.forName("LoadingCircularityProbe");
        } catch (ClassCircularityError expected) {
            circular = true;
        }
        check(circular, "self-superclass rejected with ClassCircularityError");

        // ClassFormatError: malformed class file data passed to defineClass.
        boolean format = false;
        try {
            new ClassLoader() {
                Class<?> define(byte[] bytes) {
                    return defineClass("Malformed", bytes, 0, bytes.length);
                }
            }.define(new byte[] {
                (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE, 0, 0, 0, 52
            });
        } catch (ClassFormatError expected) {
            format = true;
        }
        check(format, "malformed class bytes rejected with ClassFormatError");

        // NoClassDefFoundError: a class that uses a type whose definition cannot
        // be found by its class loader.
        Path d = Files.createTempDirectory("jls1221-ncdfe");
        try {
            Files.write(d.resolve("LoadingErrorHierarchy$UsesPresent.class"),
                    classBytes("LoadingErrorHierarchy$UsesPresent.class"));
            URLClassLoader loader = new URLClassLoader(new URL[] { d.toUri().toURL() }, null);
            try {
                boolean missing = false;
                try {
                    Class<?> use = loader.loadClass("LoadingErrorHierarchy$UsesPresent");
                    use.getDeclaredMethod("run").invoke(null);
                } catch (NoClassDefFoundError expected) {
                    missing = true;
                } catch (InvocationTargetException e) {
                    missing = e.getCause() instanceof NoClassDefFoundError;
                }
                check(missing, "use of a missing type throws NoClassDefFoundError");
            } finally {
                loader.close();
            }
        } finally {
            deleteRecursively(d);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
