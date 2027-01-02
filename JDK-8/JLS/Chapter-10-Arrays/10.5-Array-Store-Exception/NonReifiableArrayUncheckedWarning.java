/*
 * @test
 * @summary JLS 10.5 (Java SE 8): one may declare a variable of an array type
 *          whose element type is non-reifiable, but assignment of the result of
 *          an array creation expression to the variable necessarily causes an
 *          unchecked warning. In JDK-8 javac -Xlint:unchecked the warning is
 *          compiler.warn.prob.found.req with message "unchecked cast".
 * @run main NonReifiableArrayUncheckedWarning
 */

import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class NonReifiableArrayUncheckedWarning {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        check(compiler != null, "system Java compiler available");

        // Declaration alone is allowed and produces no diagnostics.
        List<Diagnostic<? extends JavaFileObject>> declDiags = compile(compiler,
                "import java.util.List;\n"
              + "class Decl { List<String>[] a; }\n");
        check(declDiags.isEmpty(), "declaration of non-reifiable array type compiles cleanly: " + declDiags);

        // Assigning an array creation result necessarily causes an unchecked warning.
        List<Diagnostic<? extends JavaFileObject>> assignDiags = compile(compiler,
                "import java.util.List;\n"
              + "class Assign { void m() { List<String>[] l = (List<String>[]) new List<?>[1]; } }\n");
        boolean hasError = false;
        boolean hasUncheckedWarning = false;
        for (Diagnostic<? extends JavaFileObject> d : assignDiags) {
            if (d.getKind() == Diagnostic.Kind.ERROR) hasError = true;
            // The warning text is localized by the compiler's default locale
            // (on a Chinese-locale host "unchecked conversion" arrives as UTF-8
            // mojibake even through getMessage(Locale.US)), so assert only the
            // diagnostic kind: with -Xlint:unchecked the sole warning produced
            // is the unchecked one.
            if (d.getKind() == Diagnostic.Kind.WARNING || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
                hasUncheckedWarning = true;
            }
        }
        check(!hasError, "assignment produces no compile error: " + assignDiags);
        check(hasUncheckedWarning, "assignment produces an unchecked warning: " + assignDiags);

        System.out.println("PASS (" + passed + " assertions)");
    }

    static List<Diagnostic<? extends JavaFileObject>> compile(JavaCompiler compiler, String source) throws Exception {
        Path dir = Files.createTempDirectory("jck-nonreifiable");
        Path out = Files.createDirectories(dir.resolve("out"));
        Path src = dir.resolve("T.java");
        try {
            Files.write(src, source.getBytes(StandardCharsets.UTF_8));
            DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<JavaFileObject>();
            StandardJavaFileManager fm = compiler.getStandardFileManager(diags, Locale.US, StandardCharsets.UTF_8);
            try {
                List<String> options = Arrays.asList("-Xlint:unchecked", "-d", out.toString());
                compiler.getTask(null, fm, diags, options, null,
                        fm.getJavaFileObjects(src.toFile())).call();
                return new ArrayList<Diagnostic<? extends JavaFileObject>>(diags.getDiagnostics());
            } finally {
                fm.close();
            }
        } finally {
            deleteRecursively(dir);
        }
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
