/*
 * @test
 * @summary JLS 18.5.2.1: when unchecked conversion was needed for applicability
 *          in 18.5.1, the constraint |R| -> T is reduced using the erasure of
 *          the return type; the raw invocation compiles with unchecked
 *          warnings and the target type still determines the invocation type.
 * @modules jdk.compiler
 * @run main RawReturnUncheckedConversion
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

public class RawReturnUncheckedConversion {
    static final String SOURCE = """
            import java.util.List;

            class RawRet {
                static <T> List<T> id(List<T> l) { return l; }
                static List<String> call(List raw) {
                    return id(raw);
                }
            }
            """;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls18521-rawret");
        try {
            Path src = dir.resolve("RawRet.java");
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
            int invocationWarnings = 0;
            int assignWarnings = 0;
            for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR)
                    throw new AssertionError("unexpected error: " + d);
                if (d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
                    if ("compiler.warn.unchecked.meth.invocation.applied".equals(d.getCode()))
                        invocationWarnings++;
                    if ("compiler.warn.prob.found.req".equals(d.getCode()))
                        assignWarnings++;
                }
            }
            if (invocationWarnings != 1 || assignWarnings != 2)
                throw new AssertionError("expected 1 invocation and 2 assign warnings, got "
                        + invocationWarnings + "/" + assignWarnings + ": "
                        + diags.getDiagnostics());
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
