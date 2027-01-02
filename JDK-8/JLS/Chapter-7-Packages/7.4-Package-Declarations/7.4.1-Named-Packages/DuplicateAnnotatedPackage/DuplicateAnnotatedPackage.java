/*
 * @test
 * @summary JLS 7.4.1 (Java SE 8): at most one annotated package declaration is
 *          permitted for a given package. Enforcement is implementation
 *          dependent; javac 8 reports compiler.err.already.annotated (error)
 *          together with compiler.warn.pkg-info.already.seen (warning) for a
 *          second annotated package declaration of package r. (The javac
 *          command-line exits with status 4 for this diagnostic, which jtreg
 *          treats as a compiler crash, so the diagnostics are checked through
 *          the JavaCompiler API.)
 * @run main DuplicateAnnotatedPackage
 */

import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class DuplicateAnnotatedPackage {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        check(compiler != null, "system Java compiler available");
        Path dir = Files.createTempDirectory("jck-dup-pkg");
        try {
            Path ann = Files.createDirectories(dir.resolve("ann"));
            Path d1 = Files.createDirectories(dir.resolve("d1"));
            Path d2 = Files.createDirectories(dir.resolve("d2"));
            Path outDir = Files.createDirectories(dir.resolve("out"));
            write(ann.resolve("Ann.java"),
                  "package ann;\n"
                + "import java.lang.annotation.*;\n"
                + "@Retention(RetentionPolicy.RUNTIME)\n"
                + "@Target(ElementType.PACKAGE)\n"
                + "public @interface Ann { int value(); }\n");
            write(d1.resolve("package-info.java"), "@Ann(1)\npackage r;\nimport ann.Ann;\n");
            write(d2.resolve("package-info.java"), "@Ann(2)\npackage r;\nimport ann.Ann;\n");

            DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<JavaFileObject>();
            StandardJavaFileManager fm = compiler.getStandardFileManager(diags, Locale.US, StandardCharsets.UTF_8);
            boolean ok;
            try {
                List<File> files = Arrays.asList(
                        ann.resolve("Ann.java").toFile(),
                        d1.resolve("package-info.java").toFile(),
                        d2.resolve("package-info.java").toFile());
                ok = compiler.getTask(null, fm, diags, Arrays.asList("-d", outDir.toString()), null,
                        fm.getJavaFileObjectsFromFiles(files)).call();
            } finally {
                fm.close();
            }
            check(!ok, "compilation fails for two annotated package declarations");
            boolean hasError = false;
            boolean hasWarn = false;
            for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR
                        && "compiler.err.already.annotated".equals(d.getCode())) {
                    hasError = true;
                }
                if ((d.getKind() == Diagnostic.Kind.WARNING || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING)
                        && "compiler.warn.pkg-info.already.seen".equals(d.getCode())) {
                    hasWarn = true;
                }
            }
            check(hasError, "compiler.err.already.annotated reported: " + diags.getDiagnostics());
            check(hasWarn, "compiler.warn.pkg-info.already.seen reported: " + diags.getDiagnostics());
        } finally {
            deleteRecursively(dir);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static void write(Path p, String s) throws IOException {
        Files.write(p, s.getBytes(StandardCharsets.UTF_8));
    }

    static void deleteRecursively(Path p) {
        try {
            if (Files.isDirectory(p)) {
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(p)) {
                    for (Path c : ds) deleteRecursively(c);
                }
            }
            Files.deleteIfExists(p);
        } catch (IOException ignore) { }
    }
}
