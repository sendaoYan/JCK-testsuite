/*
 * @test
 * @summary com.sun.xml.internal.rngom.digested.DXMLPrinter.DXMLPrinterVisitor conformance: hierarchy and declared members via reflection.
 * @run main DXMLPrinterVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DXMLPrinterVisitorTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.digested.DXMLPrinter$DXMLPrinterVisitor");
        check(c.getName().equals("com.sun.xml.internal.rngom.digested.DXMLPrinter$DXMLPrinterVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.rngom.digested.DXMLPrinter$XMLWriter"), "superclass com.sun.xml.internal.rngom.digested.DXMLPrinter$XMLWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.digested.DPatternVisitor"), "implements com.sun.xml.internal.rngom.digested.DPatternVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("on"), "declares on");
        check(ms.contains("onAttribute"), "declares onAttribute");
        check(ms.contains("onChoice"), "declares onChoice");
        check(ms.contains("onData"), "declares onData");
        check(ms.contains("onElement"), "declares onElement");
        check(ms.contains("onEmpty"), "declares onEmpty");
        check(ms.contains("onGrammar"), "declares onGrammar");
        check(ms.contains("onGroup"), "declares onGroup");
        check(ms.contains("onInterleave"), "declares onInterleave");
        check(ms.contains("onList"), "declares onList");
        check(ms.contains("onMixed"), "declares onMixed");
        check(ms.contains("onNotAllowed"), "declares onNotAllowed");
        check(ms.contains("onOneOrMore"), "declares onOneOrMore");
        check(ms.contains("onOptional"), "declares onOptional");
        check(ms.contains("onRef"), "declares onRef");
        check(ms.contains("onText"), "declares onText");
        check(ms.contains("onValue"), "declares onValue");
        check(ms.contains("onZeroOrMore"), "declares onZeroOrMore");
        check(ms.contains("unwrapChoice"), "declares unwrapChoice");
        check(ms.contains("unwrapGroup"), "declares unwrapGroup");
        check(hasCtor(c, "com.sun.xml.internal.rngom.digested.DXMLPrinter"), "declares ctor(com.sun.xml.internal.rngom.digested.DXMLPrinter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
