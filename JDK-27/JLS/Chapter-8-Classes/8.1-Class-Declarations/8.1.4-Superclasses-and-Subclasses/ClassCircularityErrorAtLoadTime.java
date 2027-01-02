/*
 * @test
 * @summary JLS 8.1.4: if circularly declared classes are detected at run time,
 *          as classes are loaded, then a ClassCircularityError is thrown.
 * @run main ClassCircularityErrorAtLoadTime
 */
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ClassCircularityErrorAtLoadTime {
    public static void main(String[] args) throws Exception {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) throw new AssertionError("system Java compiler not available");
        Path base = Files.createTempDirectory("circularity");
        try {
            // Step 1: compile A extends B and B (old versions).
            Path d1 = Files.createDirectory(base.resolve("d1"));
            write(d1.resolve("A.java"), "public class A extends B {}\n");
            write(d1.resolve("B.java"), "public class B {}\n");
            compile(javac, d1, d1.resolve("A.java"), d1.resolve("B.java"));

            // Step 2: compile B extends A against a stub A that has no superclass.
            Path d2 = Files.createDirectory(base.resolve("d2"));
            write(d2.resolve("A.java"), "public class A {}\n");
            write(d2.resolve("B.java"), "public class B extends A {}\n");
            compile(javac, d2, d2.resolve("A.java"), d2.resolve("B.java"));

            // Step 3: combine old A.class with new B.class so loading A loops.
            Path d3 = Files.createDirectory(base.resolve("d3"));
            Files.copy(d1.resolve("A.class"), d3.resolve("A.class"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(d2.resolve("B.class"), d3.resolve("B.class"), StandardCopyOption.REPLACE_EXISTING);

            try (URLClassLoader loader = new URLClassLoader(new URL[] { d3.toUri().toURL() }, null)) {
                try {
                    Class.forName("A", false, loader);
                    throw new AssertionError("expected ClassCircularityError");
                } catch (ClassCircularityError expected) {
                    // circular superclass relationship detected at load time
                }
            }
        } finally {
            deleteTree(base);
        }
        System.out.println("PASS");
    }

    static void write(Path file, String content) throws IOException {
        Files.write(file, content.getBytes("UTF-8"));
    }

    static void compile(JavaCompiler javac, Path out, Path... sources) {
        String[] args = new String[sources.length + 2];
        args[0] = "-d";
        args[1] = out.toString();
        for (int i = 0; i < sources.length; i++) args[i + 2] = sources[i].toString();
        int rc = javac.run(null, null, null, args);
        if (rc != 0) throw new AssertionError("javac failed for " + Arrays.toString(sources));
    }

    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) { }
            });
        }
    }
}
