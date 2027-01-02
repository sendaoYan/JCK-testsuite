/*
 * @test
 * @summary JLS 4.8: compile-time unchecked warnings on members of a raw type
 *          occur at an assignment to a field when erasure changes the field's
 *          type, and at an invocation when erasure changes a formal parameter
 *          type; no warning occurs for reading a field, creating an instance of
 *          a raw type, accessing a static member, or calling a member inherited
 *          from a non-generic supertype.
 * @modules jdk.compiler
 * @run main RawUncheckedWarnings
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

public class RawUncheckedWarnings {
    static final String SOURCE = """
            import java.util.ArrayList;
            import java.util.Collection;
            import java.util.Iterator;

            class Cell<E> {
                E value;
                Cell(E v) { value = v; }
                E get() { return value; }
                void set(E v) { value = v; }
            }

            class NonGeneric {
                Collection<Number> myNumbers() { return null; }
            }

            abstract class RawMembers<T> extends NonGeneric implements Collection<String> {
                static Collection<NonGeneric> cng = new ArrayList<NonGeneric>();
                void test() {
                    Cell x = new Cell<String>("abc");
                    x.set("def");
                    x.value = "ghi";
                    Object v = x.value;
                    Cell<Integer> c = new Cell<Integer>(1);
                    RawMembers rw = null;
                    Collection<Number> cn = rw.myNumbers();
                    Iterator<String> is = rw.iterator();
                    Collection<NonGeneric> cnn = rw.cng;
                }
            }
            """;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jls48-raw-warn");
        try {
            Path src = dir.resolve("RawWarn.java");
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

            int setLine = lineOf("x.set(\"def\");");
            int valueLine = lineOf("x.value = \"ghi\";");
            int iteratorLine = lineOf("rw.iterator();");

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
                if (line == setLine) {
                    expected = "compiler.warn.unchecked.call.mbr.of.raw.type";
                } else if (line == valueLine) {
                    expected = "compiler.warn.unchecked.assign.to.var";
                } else if (line == iteratorLine) {
                    expected = "compiler.warn.prob.found.req";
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
