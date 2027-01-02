/*
 * @test
 * @summary javax.lang.model.util.ElementFilter conformance: white-box structure + black-box behavior.
 * @modules jdk.compiler
 * @run main ElementFilterTest
 */

import java.util.*;
import javax.lang.model.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import com.sun.source.util.*;

public class ElementFilterTest {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    static Set<String> ifaceNames(Class<?> c) { Set<String> s = new HashSet<>(); for (Class<?> i : c.getInterfaces()) s.add(i.getName()); return s; }
    static boolean declares(Class<?> c, String name) { for (java.lang.reflect.Method m : c.getDeclaredMethods()) if (m.getName().equals(name)) return true; return false; }

    // ---- compiler harness (headless, deterministic) ----
    static javax.lang.model.util.Elements el;
    static javax.lang.model.util.Types ty;
    static com.sun.source.util.JavacTask jt;
    static javax.tools.StandardJavaFileManager fm;
    static java.nio.file.Path tmpDir;
    static void compile(String source) throws Exception {
        javax.tools.JavaCompiler c = javax.tools.ToolProvider.getSystemJavaCompiler();
        tmpDir = java.nio.file.Files.createTempDirectory("jck27bh-langmodel");
        java.nio.file.Path src = tmpDir.resolve("sample/Sample.java");
        java.nio.file.Files.createDirectories(src.getParent());
        java.nio.file.Files.write(src, source.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        javax.tools.DiagnosticCollector<javax.tools.JavaFileObject> diags = new javax.tools.DiagnosticCollector<>();
        fm = c.getStandardFileManager(diags, java.util.Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8);
        Iterable<? extends javax.tools.JavaFileObject> units = fm.getJavaFileObjectsFromFiles(java.util.Arrays.asList(src.toFile()));
        jt = (com.sun.source.util.JavacTask) c.getTask(null, fm, diags, java.util.Arrays.asList("-proc:none"), null, units);
        el = jt.getElements();
        ty = jt.getTypes();
        jt.parse();
        jt.analyze();
    }
    static void cleanup() {
        try { if (fm != null) fm.close(); } catch (java.io.IOException e) {}
        if (tmpDir != null) {
            try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.walk(tmpDir)) {
                s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> { try { java.nio.file.Files.deleteIfExists(p); } catch (java.io.IOException e) {} });
            } catch (java.io.IOException e) {}
        }
    }


    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("javax.lang.model.util.ElementFilter");
        check(c != null, "javax.lang.model.util.ElementFilter loads");
        check(c.getName().equals("javax.lang.model.util.ElementFilter"), "binary name is javax.lang.model.util.ElementFilter");
        check(java.lang.reflect.Modifier.isPublic(c.getModifiers()), "javax.lang.model.util.ElementFilter is public");
        check(!c.isInterface() && !c.isEnum(), "is a class");
        check(c.getSuperclass().getName().equals("java.lang.Object"), "superclass is java.lang.Object");
        check(declares(c, "fieldsIn"), "declares fieldsIn()");
        check(declares(c, "constructorsIn"), "declares constructorsIn()");
        check(declares(c, "methodsIn"), "declares methodsIn()");
        check(declares(c, "typesIn"), "declares typesIn()");
        check(declares(c, "packagesIn"), "declares packagesIn()");
    }

    static void testBlackBox() throws Exception {
        String src = "package sample;\n/** Doc for Sample. */\npublic class Sample implements Runnable {\n    public int field;\n    public java.util.List<String> list;\n    public Sample() {}\n    public Sample(int a) {}\n    public String method(int a) { return null; }\n    public void run() {}\n    public <T> T id(T x) { return x; }\n}\n@Deprecated class Old {}\n@interface Marker { String value(); }\n@Marker(\"unchecked\") class W {}\nenum Color { RED, GREEN }";
        compile(src);
        TypeElement sample = el.getTypeElement("sample.Sample");
        List<VariableElement> fields = ElementFilter.fieldsIn(sample.getEnclosedElements());
        List<String> fnames = new ArrayList<>();
        for (VariableElement f : fields) fnames.add(f.getSimpleName().toString());
        Collections.sort(fnames);
        check(fnames.equals(java.util.Arrays.asList("field", "list")), "fieldsIn sorted [field,list]");
        check(ElementFilter.constructorsIn(sample.getEnclosedElements()).size() == 2, "constructorsIn == 2");
        List<String> mnames = new ArrayList<>();
        for (ExecutableElement m : ElementFilter.methodsIn(sample.getEnclosedElements())) mnames.add(m.getSimpleName().toString());
        Collections.sort(mnames);
        check(mnames.equals(java.util.Arrays.asList("id", "method", "run")), "methodsIn sorted [id,method,run]");
        check(ElementFilter.typesIn(sample.getEnclosedElements()).isEmpty(), "typesIn empty (no nested types)");
        Set<Element> mixed = new HashSet<>();
        mixed.add(sample);
        mixed.add(el.getPackageElement("sample"));
        check(ElementFilter.packagesIn(mixed).size() == 1, "packagesIn == 1");
        check(ElementFilter.typesIn(mixed).size() == 1, "typesIn(mixed) == 1");
    }

    public static void main(String[] args) throws Exception {
        try {
            testWhiteBox();
            testBlackBox();
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            cleanup();
        }
    }
}
