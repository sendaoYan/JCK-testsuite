/*
 * @test
 * @summary JLS 12.2.1: Class.forName loads a class; the single-argument form
 *          also initializes it (12.4.1), while forName(name, false, loader)
 *          loads without initialization. If no definition can be found by the
 *          class loader, Class.forName throws ClassNotFoundException.
 * @run main ClassForNameLoads
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClassForNameLoads {
    // Tracked outside Loaded so that observing the flag does not itself
    // trigger Loaded's initialization (JLS 12.4.1).
    static class Tracker {
        static boolean initialized;
    }

    static class Loaded {
        static {
            Tracker.initialized = true;
        }
    }

    public static void main(String[] args) throws Exception {
        String name = "ClassForNameLoads$Loaded";
        ClassLoader cl = ClassForNameLoads.class.getClassLoader();

        if (Tracker.initialized)
            throw new AssertionError("Loaded initialized before loading");

        // initialize=false: load and link (if needed), but do not initialize.
        Class<?> notInit = Class.forName(name, false, cl);
        if (notInit != Loaded.class)
            throw new AssertionError("forName(name, false, cl) returned wrong Class");
        if (Tracker.initialized)
            throw new AssertionError("forName(name, false, cl) must not initialize");

        // Default form: loading initializes the class.
        Class<?> c = Class.forName(name);
        if (c != Loaded.class)
            throw new AssertionError("Class.forName result");
        if (!Tracker.initialized)
            throw new AssertionError("Class.forName must initialize the class");

        // Loading failure: a .class file that cannot be found by the defining
        // loader results in ClassNotFoundException (JLS 12.2.1).
        Path dir = Files.createTempDirectory("jls1221-cfnf");
        try {
            Path classFile = dir.resolve("ClassForNameLoads$Loaded.class");
            copyResource(name.replace('.', '/') + ".class", classFile);

            // Control: while the class file exists, a fresh loader defines it.
            try (URLClassLoader ucl = new URLClassLoader(
                    new URL[] { dir.toUri().toURL() }, null)) {
                Class<?> copy = Class.forName(name, false, ucl);
                if (copy == Loaded.class)
                    throw new AssertionError("distinct loader must define a distinct Class");
            }

            // Delete the class file; a new loader can no longer find it.
            Files.delete(classFile);
            try (URLClassLoader ucl = new URLClassLoader(
                    new URL[] { dir.toUri().toURL() }, null)) {
                try {
                    Class.forName(name, false, ucl);
                    throw new AssertionError("expected ClassNotFoundException");
                } catch (ClassNotFoundException expected) {
                    // expected
                }
            }
        } finally {
            deleteRecursively(dir);
        }

        System.out.println("PASS");
    }

    static void copyResource(String resource, Path target) throws Exception {
        InputStream in = ClassForNameLoads.class.getResourceAsStream(resource);
        if (in == null)
            throw new AssertionError("resource not found: " + resource);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            Files.write(target, out.toByteArray());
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
}
