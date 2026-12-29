/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.visitor.PatternWalker conformance: hierarchy and declared members via reflection.
 * @run main PatternWalkerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PatternWalkerTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.visitor.PatternWalker");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.visitor.PatternWalker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.binary.visitor.PatternVisitor"), "implements com.sun.xml.internal.rngom.binary.visitor.PatternVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("visitAfter"), "declares visitAfter");
        check(ms.contains("visitAttribute"), "declares visitAttribute");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitChoice"), "declares visitChoice");
        check(ms.contains("visitData"), "declares visitData");
        check(ms.contains("visitDataExcept"), "declares visitDataExcept");
        check(ms.contains("visitElement"), "declares visitElement");
        check(ms.contains("visitEmpty"), "declares visitEmpty");
        check(ms.contains("visitError"), "declares visitError");
        check(ms.contains("visitGroup"), "declares visitGroup");
        check(ms.contains("visitInterleave"), "declares visitInterleave");
        check(ms.contains("visitList"), "declares visitList");
        check(ms.contains("visitNotAllowed"), "declares visitNotAllowed");
        check(ms.contains("visitOneOrMore"), "declares visitOneOrMore");
        check(ms.contains("visitText"), "declares visitText");
        check(ms.contains("visitValue"), "declares visitValue");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
