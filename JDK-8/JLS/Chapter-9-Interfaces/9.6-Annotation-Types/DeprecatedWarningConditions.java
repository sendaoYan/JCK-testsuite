/*
 * @test
 * @summary JLS 9.6.4.6 (Java SE 8): a Java compiler must produce a deprecation
 *          warning when a Deprecated type, method, field, or constructor is
 *          used, unless the use is within a Deprecated entity, within an
 *          entity annotated SuppressWarnings("deprecation"), or within the
 *          same outermost class; Deprecated on a local variable or parameter
 *          has no effect; repeating a repeatable annotation whose containing
 *          annotation type is deprecated causes a deprecation warning.
 * @run main DeprecatedWarningConditions
 */

import javax.tools.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class DeprecatedWarningConditions {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String DEP =
        "class Dep {\n"
      + "    @Deprecated static void old() {}\n"
      + "    void user() { old(); }\n"
      + "}\n";

    public static void main(String[] args) throws Exception {
        // Use of Dep.old from another outermost class produces exactly one warning.
        Map<String, String> files = new LinkedHashMap<String, String>();
        files.put("Dep.java", DEP);
        files.put("Other.java", "class Other {\n    void user() { Dep.old(); }\n}\n");
        Result r = compile(files, "-Xlint:deprecation");
        check(r.ok, "deprecation test compiles: " + r.diags);
        List<Diagnostic<? extends JavaFileObject>> warnings = deprecationWarnings(r.diags);
        check(warnings.size() == 1, "exactly one deprecation warning: " + r.diags);
        Diagnostic<? extends JavaFileObject> w = warnings.get(0);
        check(w.getCode().equals("compiler.warn.has.been.deprecated"),
              "warning code is has.been.deprecated: " + w.getCode());
        check(w.getSource() != null && w.getSource().getName().endsWith("Other.java"),
              "warning reported in Other.java, not within same outermost class Dep: " + w.getSource());
        check(w.getMessage(Locale.US).contains("old()"), "warning names deprecated method: " + w.getMessage(Locale.US));

        // Suppressed by @SuppressWarnings("deprecation").
        files = new LinkedHashMap<String, String>();
        files.put("Dep.java", DEP);
        files.put("Supp.java",
                "class Supp {\n"
              + "    @SuppressWarnings(\"deprecation\") void user() { Dep.old(); }\n"
              + "}\n");
        r = compile(files, "-Xlint:deprecation");
        check(r.ok, "suppressed source compiles: " + r.diags);
        check(deprecationWarnings(r.diags).isEmpty(), "suppressed use produces no deprecation warning: " + r.diags);

        // Use within a @Deprecated entity produces no warning.
        files = new LinkedHashMap<String, String>();
        files.put("Dep.java", DEP);
        files.put("OldUser.java",
                "@Deprecated class OldUser {\n"
              + "    void user() { Dep.old(); }\n"
              + "}\n");
        r = compile(files, "-Xlint:deprecation");
        check(r.ok, "deprecated entity source compiles: " + r.diags);
        check(deprecationWarnings(r.diags).isEmpty(),
              "use within @Deprecated entity produces no deprecation warning: " + r.diags);

        // @Deprecated on local variable or parameter has no effect.
        files = new LinkedHashMap<String, String>();
        files.put("Local.java",
                "class Local {\n"
              + "    void m() {\n"
              + "        @Deprecated int x = 1;\n"
              + "        int y = x;\n"
              + "    }\n"
              + "    void p(@Deprecated int q) { int r = q; }\n"
              + "}\n");
        r = compile(files, "-Xlint:deprecation");
        check(r.ok, "local/parameter @Deprecated source compiles: " + r.diags);
        check(deprecationWarnings(r.diags).isEmpty(),
              "@Deprecated on local variable/parameter produces no warning on use: " + r.diags);

        // Repeating @Foo when its containing annotation type Foos is deprecated.
        files = new LinkedHashMap<String, String>();
        files.put("Cont.java",
                "import java.lang.annotation.*;\n"
              + "@Deprecated @interface Foos { Foo[] value(); }\n"
              + "@Repeatable(Foos.class) @interface Foo {}\n"
              + "@Foo @Foo class C {}\n");
        r = compile(files, "-Xlint:deprecation");
        check(r.ok, "deprecated container source compiles: " + r.diags);
        List<Diagnostic<? extends JavaFileObject>> cw = deprecationWarnings(r.diags);
        boolean mentionsFoos = false;
        for (Diagnostic<? extends JavaFileObject> d : cw) {
            if (d.getMessage(Locale.US).contains("Foos")) mentionsFoos = true;
        }
        check(!cw.isEmpty() && mentionsFoos,
              "deprecated containing annotation type causes deprecation warning: " + r.diags);

        System.out.println("PASS (" + passed + " assertions)");
    }

    static List<Diagnostic<? extends JavaFileObject>> deprecationWarnings(
            List<Diagnostic<? extends JavaFileObject>> diags) {
        List<Diagnostic<? extends JavaFileObject>> out = new ArrayList<Diagnostic<? extends JavaFileObject>>();
        for (Diagnostic<? extends JavaFileObject> d : diags) {
            if ((d.getKind() == Diagnostic.Kind.WARNING || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING)
                    && "compiler.warn.has.been.deprecated".equals(d.getCode())) {
                out.add(d);
            }
        }
        return out;
    }

    static class Result {
        boolean ok;
        List<Diagnostic<? extends JavaFileObject>> diags;
    }

    static Result compile(Map<String, String> files, String... options) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new AssertionError("system Java compiler not available");
        Path dir = Files.createTempDirectory("jck-deprecated");
        try {
            Path out = Files.createDirectories(dir.resolve("out"));
            List<Path> sources = new ArrayList<Path>();
            for (Map.Entry<String, String> e : files.entrySet()) {
                Path src = dir.resolve(e.getKey());
                Files.write(src, e.getValue().getBytes(StandardCharsets.UTF_8));
                sources.add(src);
            }
            DiagnosticCollector<JavaFileObject> collector = new DiagnosticCollector<JavaFileObject>();
            StandardJavaFileManager fm = compiler.getStandardFileManager(collector, Locale.US, StandardCharsets.UTF_8);
            try {
                List<String> opts = new ArrayList<String>();
                opts.add("-d");
                opts.add(out.toString());
                opts.addAll(Arrays.asList(options));
                Result r = new Result();
                r.ok = compiler.getTask(null, fm, collector, opts, null,
                        fm.getJavaFileObjectsFromFiles(toFiles(sources))).call();
                r.diags = new ArrayList<Diagnostic<? extends JavaFileObject>>(collector.getDiagnostics());
                return r;
            } finally {
                fm.close();
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static List<java.io.File> toFiles(List<Path> paths) {
        List<java.io.File> out = new ArrayList<java.io.File>();
        for (Path p : paths) out.add(p.toFile());
        return out;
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
