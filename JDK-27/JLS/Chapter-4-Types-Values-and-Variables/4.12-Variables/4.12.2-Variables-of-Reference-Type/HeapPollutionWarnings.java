/*
 * @test
 * @summary JLS 4.12.2: assigning a raw List to a List<String> gives a
 *          compile-time unchecked warning; invoking a varargs method with a
 *          non-reifiable element type gives an unchecked warning at the call
 *          site (and on the declaration), while the unsafe aliasing assignment
 *          array[0] = tmpList gets no warning.
 * @modules jdk.compiler
 * @run main HeapPollutionWarnings
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

public class HeapPollutionWarnings {
    static final String SOURCE = """
            import java.util.ArrayList;
            import java.util.Arrays;
            import java.util.List;

            class HeapSource {
                static void m(List<String>... stringLists) {
                    Object[] array = stringLists;
                    List<Integer> tmpList = Arrays.asList(42);
                    array[0] = tmpList;
                    String s = stringLists[0].get(0);
                }

                void rawAssignment() {
                    List l = new ArrayList<Number>();
                    List<String> ls = l;
                }

                void call() {
                    m(new ArrayList<String>());
                }
            }
            """;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls4122-heap-warn");
        try {
            Path src = dir.resolve("HeapSource.java");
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

            int declLine = lineOf("static void m(List<String>... stringLists)");
            int assignLine = lineOf("List<String> ls = l;");
            int callLine = lineOf("m(new ArrayList<String>());");

            List<Diagnostic<? extends JavaFileObject>> warnings = new ArrayList<>();
            for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics()) {
                if (d.getKind() == Diagnostic.Kind.ERROR) {
                    throw new AssertionError("unexpected error: " + d);
                }
                if (d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
                    warnings.add(d);
                }
            }
            if (warnings.size() != 3) {
                throw new AssertionError("expected exactly 3 unchecked warnings, got "
                        + warnings.size() + ": " + warnings);
            }
            for (Diagnostic<? extends JavaFileObject> w : warnings) {
                long line = w.getLineNumber();
                String expected;
                if (line == declLine) {
                    expected = "compiler.warn.unchecked.varargs.non.reifiable.type";
                } else if (line == assignLine) {
                    expected = "compiler.warn.prob.found.req";
                } else if (line == callLine) {
                    expected = "compiler.warn.unchecked.generic.array.creation";
                } else {
                    throw new AssertionError("unexpected warning at line " + line + ": " + w);
                }
                if (!expected.equals(w.getCode())) {
                    throw new AssertionError("line " + line + ": expected " + expected
                            + ", got " + w.getCode());
                }
            }
            System.out.println("PASS");
        } finally {
            deleteRecursively(dir);
        }
    }

    static int lineOf(String marker) {
        String[] lines = SOURCE.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].contains(marker)) return i + 1;
        }
        throw new AssertionError("marker not found: " + marker);
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            s.sorted(Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
