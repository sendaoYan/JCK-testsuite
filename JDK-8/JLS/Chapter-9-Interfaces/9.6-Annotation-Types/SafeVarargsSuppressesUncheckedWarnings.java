/*
 * @test
 * @summary JLS 9.6.4.7 (Java SE 8): SafeVarargs on a static method, a final
 *          instance method, or a constructor with non-reifiable variable arity
 *          parameter prevents unchecked warnings for the declaration and its
 *          invocations; an unannotated variable arity method produces both
 *          declaration and invocation warnings.
 * @run main SafeVarargsSuppressesUncheckedWarnings
 */

import javax.tools.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SafeVarargsSuppressesUncheckedWarnings {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SAFE =
        "import java.util.*;\n"
      + "class Safe {\n"
      + "    @SafeVarargs static <T> List<T> of(T... xs) { return Arrays.asList(xs); }\n"
      + "    @SafeVarargs final List<List<String>> f(List<String>... xs) { return Arrays.asList(xs); }\n"
      + "    @SafeVarargs Safe(List<String>... xs) {}\n"
      + "    void use() {\n"
      + "        of(new ArrayList<String>(), new ArrayList<String>());\n"
      + "        new Safe().f(new ArrayList<String>());\n"
      + "        new Safe(new ArrayList<String>());\n"
      + "    }\n"
      + "}\n";

    static final String PLAIN =
        "import java.util.*;\n"
      + "class Plain {\n"
      + "    void plain(List<String>... x) {}\n"
      + "    void use() { plain(new ArrayList<String>()); }\n"
      + "}\n";

    public static void main(String[] args) throws Exception {
        Result safe = compile("Safe", SAFE, "-Xlint:unchecked");
        check(safe.ok, "SafeVarargs declarations compile: " + safe.diags);
        int safeUnchecked = 0;
        for (Diagnostic<? extends JavaFileObject> d : safe.diags) {
            if (d.getKind() == Diagnostic.Kind.ERROR) throw new AssertionError("unexpected error: " + d);
            if (d.getMessage(Locale.US).toLowerCase(Locale.US).contains("unchecked")) safeUnchecked++;
        }
        check(safeUnchecked == 0, "no unchecked warnings for @SafeVarargs declarations and invocations: " + safe.diags);

        Result plain = compile("Plain", PLAIN, "-Xlint:unchecked");
        check(plain.ok, "control compiles: " + plain.diags);
        List<String> codes = new ArrayList<String>();
        for (Diagnostic<? extends JavaFileObject> d : plain.diags) {
            if (d.getKind() == Diagnostic.Kind.WARNING || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
                codes.add(d.getCode());
            }
        }
        check(codes.contains("compiler.warn.unchecked.varargs.non.reifiable.type"),
              "control produces declaration warning: " + codes);
        check(codes.contains("compiler.warn.unchecked.generic.array.creation"),
              "control produces invocation warning: " + codes);
        check(codes.size() == 2, "control produces exactly two unchecked warnings: " + codes);
        System.out.println("PASS (" + passed + " assertions)");
    }

    static class Result {
        boolean ok;
        List<Diagnostic<? extends JavaFileObject>> diags;
    }

    static Result compile(String className, String source, String... options) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new AssertionError("system Java compiler not available");
        Path dir = Files.createTempDirectory("jck-safevarargs");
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
