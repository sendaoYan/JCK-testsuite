/*
 * @test
 * @summary JLS 4.3.4: reference types with the same binary name loaded by
 *          different class loaders are distinct run-time types; isInstance
 *          returns false and cast throws ClassCastException across loaders.
 *          Array types with different component types are also distinct.
 * @modules jdk.compiler
 * @run main CrossLoaderSameNameTypes
 */

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class CrossLoaderSameNameTypes {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls434-loaders");
        try {
            Path src = dir.resolve("X.java");
            Files.writeString(src, "public class X { }\n", StandardCharsets.UTF_8);
            JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
            if (jc == null) throw new AssertionError("no system Java compiler");
            int rc = jc.run(null, null, null, "-d", dir.toString(), src.toString());
            if (rc != 0) throw new AssertionError("javac failed: rc=" + rc);
            Files.delete(src);

            URL url = dir.toUri().toURL();
            try (URLClassLoader l1 = new URLClassLoader(new URL[] { url }, null);
                 URLClassLoader l2 = new URLClassLoader(new URL[] { url }, null)) {
                Class<?> c1 = l1.loadClass("X");
                Class<?> c2 = l2.loadClass("X");
                if (c1 == c2) {
                    throw new AssertionError("different loaders must define distinct types");
                }
                if (!c1.getName().equals(c2.getName())) {
                    throw new AssertionError("same binary name expected");
                }

                Object o1 = c1.getDeclaredConstructor().newInstance();
                Object o2 = c2.getDeclaredConstructor().newInstance();
                if (!c1.isInstance(o1)) throw new AssertionError("c1.isInstance(o1) must be true");
                if (c1.isInstance(o2)) throw new AssertionError("c1.isInstance(o2) must be false");
                if (c2.isInstance(o1)) throw new AssertionError("c2.isInstance(o1) must be false");
                try {
                    c1.cast(o2);
                    throw new AssertionError("expected ClassCastException from c1.cast(o2)");
                } catch (ClassCastException expected) {
                    if (!"Cannot cast X to X".equals(expected.getMessage())) {
                        throw new AssertionError("unexpected message: " + expected.getMessage());
                    }
                }
            }

            // Array types with different component types are distinct run-time types.
            if (new String[0].getClass() == new Object[0].getClass()) {
                throw new AssertionError("String[] and Object[] are distinct run-time types");
            }
            if (new String[0].getClass() != String[].class) {
                throw new AssertionError("String[] class literal");
            }
        } finally {
            deleteRecursively(dir);
        }
        System.out.println("PASS");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            s.sorted(Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
