/*
 * @test
 * @summary JLS 14.11.3: if no switch label applies to the selector value of an
 *          enhanced switch statement, a MatchException is thrown. An exhaustive
 *          switch compiled against an old sealed hierarchy throws MatchException
 *          when a later-permitted subtype value is supplied at run time.
 * @run main EnhancedSwitchMatchException
 */

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class EnhancedSwitchMatchException {
    public static void main(String[] args) throws Exception {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) throw new AssertionError("system Java compiler not available");
        Path base = Files.createTempDirectory("matchex");
        try {
            Path oldSrc = Files.createDirectories(base.resolve("old/src/p"));
            Path oldOut = Files.createDirectories(base.resolve("old/classes"));
            write(oldSrc.resolve("Shape.java"),
                    "package p;\npublic sealed interface Shape permits Circle, Square {}\n");
            write(oldSrc.resolve("Circle.java"),
                    "package p;\npublic record Circle(int r) implements Shape {}\n");
            write(oldSrc.resolve("Square.java"),
                    "package p;\npublic record Square(int s) implements Shape {}\n");
            write(oldSrc.resolve("Use.java"),
                    "package p;\npublic class Use {\n"
                    + "    public static int use(Shape sh) {\n"
                    + "        switch (sh) {\n"
                    + "            case Circle c -> { return 1; }\n"
                    + "            case Square s -> { return 2; }\n"
                    + "        }\n"
                    + "    }\n"
                    + "}\n");
            compile(javac, oldOut, null,
                    oldSrc.resolve("Shape.java"), oldSrc.resolve("Circle.java"),
                    oldSrc.resolve("Square.java"), oldSrc.resolve("Use.java"));

            // Recompile the sealed interface with one more permitted subtype.
            Path newSrc = Files.createDirectories(base.resolve("new/src/p"));
            Path newOut = Files.createDirectories(base.resolve("new/classes"));
            write(newSrc.resolve("Shape.java"),
                    "package p;\npublic sealed interface Shape permits Circle, Square, Triangle {}\n");
            write(newSrc.resolve("Triangle.java"),
                    "package p;\npublic record Triangle(int x) implements Shape {}\n");
            compile(javac, newOut, oldOut.toString(),
                    newSrc.resolve("Shape.java"), newSrc.resolve("Triangle.java"));

            Path combined = Files.createDirectories(base.resolve("combined/p"));
            Files.copy(newOut.resolve("p/Shape.class"), combined.resolve("Shape.class"));
            Files.copy(newOut.resolve("p/Triangle.class"), combined.resolve("Triangle.class"));
            Files.copy(oldOut.resolve("p/Circle.class"), combined.resolve("Circle.class"));
            Files.copy(oldOut.resolve("p/Square.class"), combined.resolve("Square.class"));
            Files.copy(oldOut.resolve("p/Use.class"), combined.resolve("Use.class"));

            try (URLClassLoader loader = new URLClassLoader(
                    new URL[] { combined.getParent().toUri().toURL() }, null)) {
                Class<?> shape = Class.forName("p.Shape", false, loader);
                Class<?> triangle = Class.forName("p.Triangle", true, loader);
                Object t = triangle.getConstructor(int.class).newInstance(3);
                Class<?> use = Class.forName("p.Use", true, loader);
                try {
                    use.getMethod("use", shape).invoke(null, t);
                    throw new AssertionError("expected MatchException");
                } catch (InvocationTargetException e) {
                    if (!(e.getCause() instanceof MatchException))
                        throw new AssertionError("expected MatchException, got " + e.getCause());
                }

                // The old binary still matches the old permitted subtypes.
                Class<?> circle = Class.forName("p.Circle", true, loader);
                Object c = circle.getConstructor(int.class).newInstance(1);
                Object r = use.getMethod("use", shape).invoke(null, c);
                if (!Integer.valueOf(1).equals(r))
                    throw new AssertionError("old subtype result: " + r);
            }
        } finally {
            deleteTree(base);
        }
        System.out.println("PASS");
    }

    static void write(Path file, String content) throws IOException {
        Files.write(file, content.getBytes("UTF-8"));
    }

    static void compile(JavaCompiler javac, Path out, String classPath, Path... sources) {
        java.util.List<String> args = new java.util.ArrayList<>();
        args.add("-d");
        args.add(out.toString());
        if (classPath != null) {
            args.add("-cp");
            args.add(classPath);
        }
        for (Path s : sources) args.add(s.toString());
        int rc = javac.run(null, null, null, args.toArray(new String[0]));
        if (rc != 0) throw new AssertionError("javac failed for " + args);
    }

    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) { }
            });
        }
    }
}
