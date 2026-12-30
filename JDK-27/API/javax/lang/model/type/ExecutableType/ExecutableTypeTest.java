/*
 * @test
 * @summary javax.lang.model.type.ExecutableType conformance: white-box structure + black-box behavior.
 * @modules jdk.compiler
 * @run main ExecutableTypeTest
 */

import java.util.*;
import javax.lang.model.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import com.sun.source.util.*;

public class ExecutableTypeTest {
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
        Class<?> c = Class.forName("javax.lang.model.type.ExecutableType");
        check(c != null, "javax.lang.model.type.ExecutableType loads");
        check(c.getName().equals("javax.lang.model.type.ExecutableType"), "binary name is javax.lang.model.type.ExecutableType");
        check(java.lang.reflect.Modifier.isPublic(c.getModifiers()), "javax.lang.model.type.ExecutableType is public");
        check(c.isInterface() && !c.isAnnotation(), "is a plain interface");
        check(ifaceNames(c).contains("javax.lang.model.type.TypeMirror"), "extends javax.lang.model.type.TypeMirror");
        check(declares(c, "getTypeVariables"), "declares getTypeVariables()");
        check(declares(c, "getReturnType"), "declares getReturnType()");
        check(declares(c, "getParameterTypes"), "declares getParameterTypes()");
        check(declares(c, "getReceiverType"), "declares getReceiverType()");
        check(declares(c, "getThrownTypes"), "declares getThrownTypes()");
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
        ExecutableElement method = null, ctor = null, id = null;
        for (Element e : sample.getEnclosedElements()) {
            if (e.getSimpleName().contentEquals("method")) method = (ExecutableElement) e;
            if (e.getKind() == ElementKind.CONSTRUCTOR && ((ExecutableElement) e).getParameters().isEmpty()) ctor = (ExecutableElement) e;
            if (e.getSimpleName().contentEquals("id")) id = (ExecutableElement) e;
        }
        ExecutableType mt = (ExecutableType) method.asType();
        check(mt.getReturnType().getKind() == TypeKind.DECLARED && "java.lang.String".equals(mt.getReturnType().toString()), "method return String");
        check(mt.getParameterTypes().size() == 1 && mt.getParameterTypes().get(0).getKind() == TypeKind.INT, "method one int param");
        check(mt.getTypeVariables().isEmpty(), "method no type variables");
        check(mt.getThrownTypes().isEmpty(), "method no thrown types");
        check(mt.getReceiverType().getKind() == TypeKind.NONE, "method receiver type NONE (no explicit receiver)");
        ExecutableType ct = (ExecutableType) ctor.asType();
        check(ct.getReturnType().getKind() == TypeKind.VOID, "constructor return VOID");
        ExecutableType idt = (ExecutableType) id.asType();
        check(idt.getTypeVariables().size() == 1 && idt.getTypeVariables().get(0).getKind() == TypeKind.TYPEVAR, "generic method one type variable");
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
