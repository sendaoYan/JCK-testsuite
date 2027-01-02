/*
 * @test
 * @summary JLS 9.6.4.5 (Java SE 8): a program declaration annotated with
 *          SuppressWarnings("unchecked") must not cause the compiler to report
 *          unchecked warnings arising from the annotated declaration or any of
 *          its parts; without it the same declaration produces an unchecked
 *          warning.
 * @run main SuppressWarningsUncheckedSuppresses
 */

import javax.tools.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SuppressWarningsUncheckedSuppresses {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String ANNOTATED =
        "import java.util.*;\n"
      + "class Annotated {\n"
      + "    @SuppressWarnings(\"unchecked\")\n"
      + "    void m() {\n"
      + "        List<String> l = (List<String>) new ArrayList();\n"
      + "        class Local { List<String> f() { return (List<String>) new ArrayList(); } }\n"
      + "        Runnable r = new Runnable() {\n"
      + "            public void run() { List<String> x = (List<String>) new ArrayList(); }\n"
      + "        };\n"
      + "        new Local().f(); r.run();\n"
      + "    }\n"
      + "}\n";

    static final String PLAIN =
        "import java.util.*;\n"
      + "class Plain {\n"
      + "    void m() { List<String> l = (List<String>) new ArrayList(); }\n"
      + "}\n";

    public static void main(String[] args) throws Exception {
        Result annotated = compile("Annotated", ANNOTATED, "-Xlint:unchecked", "-Werror");
        check(annotated.ok, "annotated declaration compiles under -Xlint:unchecked -Werror: " + annotated.diags);
        check(annotated.diags.isEmpty(), "no diagnostics from annotated declaration: " + annotated.diags);

        Result plain = compile("Plain", PLAIN, "-Xlint:unchecked");
        check(plain.ok, "control declaration compiles");
        boolean unchecked = false;
        for (Diagnostic<? extends JavaFileObject> d : plain.diags) {
            // Locale-independent: the warning text is localized on a
            // Chinese-locale host, so assert only the diagnostic kind (the sole
            // -Xlint:unchecked warning is the unchecked one).
            if (d.getKind() == Diagnostic.Kind.WARNING || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
                unchecked = true;
            }
        }
        check(unchecked, "control declaration produces unchecked warning: " + plain.diags);

        Result plainWerror = compile("Plain", PLAIN, "-Xlint:unchecked", "-Werror");
        check(!plainWerror.ok, "control declaration fails under -Xlint:unchecked -Werror");
        System.out.println("PASS (" + passed + " assertions)");
    }

    static class Result {
        boolean ok;
        List<Diagnostic<? extends JavaFileObject>> diags;
    }

    static Result compile(String className, String source, String... options) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new AssertionError("system Java compiler not available");
        Path dir = Files.createTempDirectory("jck-suppress-warn");
        try {
            Path out = Files.createDirectories(dir.resolve("out"));
            Path src = dir.resolve(className + ".java");
            Files.write(src, source.getBytes(StandardCharsets.UTF_8));
            DiagnosticCollector<JavaFileObject> collector = new DiagnosticCollector<JavaFileObject>();
            StandardJavaFileManager fm = compiler.getStandardFileManager(collector, Locale.US, StandardCharsets.UTF_8);
            try {
                List<String> opts = new ArrayList<String>();
                opts.add("-d");
                opts.add(out.toString());
                opts.addAll(Arrays.asList(options));
                Result r = new Result();
                r.ok = compiler.getTask(null, fm, collector, opts, null,
                        fm.getJavaFileObjects(src.toFile())).call();
                r.diags = new ArrayList<Diagnostic<? extends JavaFileObject>>(collector.getDiagnostics());
                return r;
            } finally {
                fm.close();
            }
        } finally {
            deleteRecursively(dir);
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
