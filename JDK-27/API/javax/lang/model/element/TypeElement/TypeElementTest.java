/*
 * @test
 * @summary javax.lang.model.element.TypeElement conformance: white-box structure + black-box behavior.
 * @modules jdk.compiler
 * @run main TypeElementTest
 */

import java.util.*;
import javax.lang.model.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import com.sun.source.util.*;

public class TypeElementTest {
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
        java.nio.file.Files.writeString(src, source, java.nio.charset.StandardCharsets.UTF_8);
        javax.tools.DiagnosticCollector<javax.tools.JavaFileObject> diags = new javax.tools.DiagnosticCollector<>();
        fm = c.getStandardFileManager(diags, java.util.Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8);
        Iterable<? extends javax.tools.JavaFileObject> units = fm.getJavaFileObjectsFromFiles(java.util.List.of(src.toFile()));
        jt = (com.sun.source.util.JavacTask) c.getTask(null, fm, diags, java.util.List.of("-proc:none"), null, units);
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
        Class<?> c = Class.forName("javax.lang.model.element.TypeElement");
        check(c != null, "javax.lang.model.element.TypeElement loads");
        check(c.getName().equals("javax.lang.model.element.TypeElement"), "binary name is javax.lang.model.element.TypeElement");
        check(java.lang.reflect.Modifier.isPublic(c.getModifiers()), "javax.lang.model.element.TypeElement is public");
        check(c.isInterface() && !c.isAnnotation(), "is a plain interface");
        check(ifaceNames(c).contains("javax.lang.model.element.Element"), "extends javax.lang.model.element.Element");
        check(ifaceNames(c).contains("javax.lang.model.element.Parameterizable"), "extends javax.lang.model.element.Parameterizable");
        check(ifaceNames(c).contains("javax.lang.model.element.QualifiedNameable"), "extends javax.lang.model.element.QualifiedNameable");
        check(declares(c, "getNestingKind"), "declares getNestingKind()");
        check(declares(c, "getQualifiedName"), "declares getQualifiedName()");
        check(declares(c, "getSuperclass"), "declares getSuperclass()");
        check(declares(c, "getInterfaces"), "declares getInterfaces()");
        check(declares(c, "getTypeParameters"), "declares getTypeParameters()");
        check(declares(c, "getRecordComponents"), "declares getRecordComponents()");
        check(declares(c, "getPermittedSubclasses"), "declares getPermittedSubclasses()");
    }

    static void testBlackBox() throws Exception {
        String src = """
package sample;
/** Doc for Sample. */
public class Sample implements Runnable {
    public int field;
    public java.util.List<String> list;
    public Sample() {}
    public Sample(int a) {}
    public String method(int a) { return null; }
    public void run() {}
    public <T> T id(T x) { return x; }
}
record Rec(int x) {}
@Deprecated class Old {}
@interface Marker { String value(); }
@Marker("unchecked") class W {}
enum Color { RED, GREEN }
""";
        compile(src);
        TypeElement sample = el.getTypeElement("sample.Sample");
        check(sample.getNestingKind() == NestingKind.TOP_LEVEL, "TOP_LEVEL");
        check(sample.getQualifiedName().contentEquals("sample.Sample"), "qualifiedName");
        check("java.lang.Object".equals(sample.getSuperclass().toString()), "superclass Object");
        check(sample.getInterfaces().size() == 1 && "java.lang.Runnable".equals(sample.getInterfaces().get(0).toString()), "implements Runnable");
        check(sample.getTypeParameters().isEmpty(), "no type params");
        TypeElement rec = el.getTypeElement("sample.Rec");
        check(rec.getRecordComponents().size() == 1, "Rec one record component");
        check(rec.getRecordComponents().get(0).getSimpleName().contentEquals("x"), "record component x");
        check(el.getTypeElement("java.lang.String").getPermittedSubclasses() != null, "permitted subclasses non-null");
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
