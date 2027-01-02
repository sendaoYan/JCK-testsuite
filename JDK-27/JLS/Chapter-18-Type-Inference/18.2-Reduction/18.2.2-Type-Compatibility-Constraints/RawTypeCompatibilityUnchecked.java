/*
 * @test
 * @summary JLS 18.2.2: a raw type argument G or raw array G[] reduces a type
 *          compatibility constraint to true as an implicit unchecked
 *          conversion, so a generic method is applicable and its invocation
 *          produces unchecked warnings while the target type still infers the
 *          type argument.
 * @modules jdk.compiler
 * @run main RawTypeCompatibilityUnchecked
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

public class RawTypeCompatibilityUnchecked {
    static final String SOURCE = """
            import java.util.List;

            class RawArg {
                static <T> List<T> id(List<T> l) { return l; }
                static <T> List<T>[] idArr(List<T>[] a) { return a; }

                @SuppressWarnings("rawtypes")
                void m(List raw, List[] rawArr) {
                    List<String> l = id(raw);
                    List<String>[] la = idArr(rawArr);
                }
            }
            """;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls1822-raw");
        try {
            Path src = dir.resolve("RawArg.java");
            Files.writeString(src, SOURCE, StandardCharsets.UTF_8);
            JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
            if (jc == null) throw new AssertionError("no system Java compiler");
            DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<>();
            boolean ok;
            try (StandardJavaFileManager fm =
                    jc.getStandardFileManager(diags, Locale.US, StandardCharsets.UTF_8)) {
                List<String> opts = List.of("-Xlint:unchecked", "-XDrawDiagnostics",
                        "-d", dir.toString());
                ok = Boolean.TRUE.equals(jc.getTask(null, fm, diags, opts, null,
                        fm.getJavaFileObjects(src)).call());
            }
            if (!ok) throw new AssertionError("javac reported errors");
            int uncheckedCalls = 0;
            for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR)
                    throw new AssertionError("unexpected error: " + d);
                if (d.getKind() == Diagnostic.Kind.MANDATORY_WARNING
                        && "compiler.warn.unchecked.meth.invocation.applied".equals(d.getCode()))
                    uncheckedCalls++;
            }
            if (uncheckedCalls != 2)
                throw new AssertionError("expected 2 unchecked invocation warnings, got "
                        + uncheckedCalls + ": " + diags.getDiagnostics());
            System.out.println("PASS");
        } finally {
            deleteRecursively(dir);
        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            s.sorted(Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
