/*
 * @test
 * @summary JLS 9.1.3/12.2.1 (Java SE 8): if two interfaces mutually extend each
 *          other in class files, loading the first interface throws
 *          ClassCircularityError even though source compilation would reject
 *          the circularity.
 * @run main InterfaceCircularityClassCircularityError
 */

import javax.tools.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class InterfaceCircularityClassCircularityError {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        check(compiler != null, "system Java compiler available");
        Path base = Files.createTempDirectory("jck-circular-iface");
        try {
            Path stubA = Files.createDirectories(base.resolve("stubA"));
            Path stubB = Files.createDirectories(base.resolve("stubB"));
            Path realA = Files.createDirectories(base.resolve("realA"));
            Path realB = Files.createDirectories(base.resolve("realB"));
            // Compile each interface against a stub of the other so neither
            // compilation sees the cycle, then mix the two class files.
            check(compile(compiler, stubA, "A.java", "interface A {}", null),
                  "compile stub A");
            check(compile(compiler, stubB, "B.java", "interface B {}", null),
                  "compile stub B");
            check(compile(compiler, realA, "A.java", "interface A extends B {}", stubB),
                  "compile A extends B");
            check(compile(compiler, realB, "B.java", "interface B extends A {}", stubA),
                  "compile B extends A");

            final byte[] aBytes = Files.readAllBytes(realA.resolve("A.class"));
            final byte[] bBytes = Files.readAllBytes(realB.resolve("B.class"));
            ClassLoader loader = new ClassLoader(null) {
                protected Class<?> findClass(String name) throws ClassNotFoundException {
                    if (name.equals("A")) return defineClass(name, aBytes, 0, aBytes.length);
                    if (name.equals("B")) return defineClass(name, bBytes, 0, bBytes.length);
                    throw new ClassNotFoundException(name);
                }
            };
            Throwable thrown = null;
            try {
                loader.loadClass("A");
            } catch (Throwable t) {
                thrown = t;
            }
            check(thrown instanceof ClassCircularityError,
                  "loading mutually extending interfaces throws ClassCircularityError, got " + thrown);
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(base);
        }
    }

    static boolean compile(JavaCompiler compiler, Path dir, String file, String source, Path cp) throws Exception {
        Path src = dir.resolve(file);
        Files.write(src, source.getBytes(StandardCharsets.UTF_8));
        DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<JavaFileObject>();
        StandardJavaFileManager fm = compiler.getStandardFileManager(diags, Locale.US, StandardCharsets.UTF_8);
        try {
            List<String> options = new ArrayList<String>();
            options.add("-d");
            options.add(dir.toString());
            if (cp != null) {
                options.add("-cp");
                options.add(cp.toString());
            }
            boolean ok = compiler.getTask(null, fm, diags, options, null,
                    fm.getJavaFileObjects(src.toFile())).call();
            return ok && diags.getDiagnostics().isEmpty();
        } finally {
            fm.close();
        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try {
            Files.walk(p).sorted(Comparator.reverseOrder()).forEach(x -> {
                try { Files.deleteIfExists(x); } catch (IOException ignore) { }
            });
        } catch (IOException ignore) { }
    }
}
