/*
 * @test
 * @summary com.sun.tools.javac.processing.PrintingProcessor.PrintingElementVisitor conformance: hierarchy and declared members via reflection.
 * @run main PrintingElementVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PrintingElementVisitorTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("com.sun.tools.javac.processing.PrintingProcessor$PrintingElementVisitor");
        check(c.getName().equals("com.sun.tools.javac.processing.PrintingProcessor$PrintingElementVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.lang.model.util.SimpleElementVisitor8"), "superclass javax.lang.model.util.SimpleElementVisitor8");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("defaultAction"), "declares defaultAction");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("printAnnotations"), "declares printAnnotations");
        check(ms.contains("printAnnotationsInline"), "declares printAnnotationsInline");
        check(ms.contains("printDocComment"), "declares printDocComment");
        check(ms.contains("printFormalTypeParameters"), "declares printFormalTypeParameters");
        check(ms.contains("printInterfaces"), "declares printInterfaces");
        check(ms.contains("printModifiers"), "declares printModifiers");
        check(ms.contains("printParameters"), "declares printParameters");
        check(ms.contains("printThrows"), "declares printThrows");
        check(ms.contains("visitExecutable"), "declares visitExecutable");
        check(ms.contains("visitPackage"), "declares visitPackage");
        check(ms.contains("visitType"), "declares visitType");
        check(ms.contains("visitTypeParameter"), "declares visitTypeParameter");
        check(ms.contains("visitVariable"), "declares visitVariable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("elementUtils"), "declares field elementUtils");
        check(fs.contains("indentation"), "declares field indentation");
        check(fs.contains("spaces"), "declares field spaces");
        check(fs.contains("writer"), "declares field writer");
        check(hasCtor(c, "java.io.Writer", "javax.lang.model.util.Elements"), "declares ctor(java.io.Writer,javax.lang.model.util.Elements)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
