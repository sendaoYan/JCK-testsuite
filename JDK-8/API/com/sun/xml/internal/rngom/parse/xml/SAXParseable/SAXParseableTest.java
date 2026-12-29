/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.xml.SAXParseable conformance: hierarchy and declared members via reflection.
 * @run main SAXParseableTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SAXParseableTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.xml.SAXParseable");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.xml.SAXParseable"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.parse.Parseable"), "implements com.sun.xml.internal.rngom.parse.Parseable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("makeInputSource"), "declares makeInputSource");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseExternal"), "declares parseExternal");
        check(ms.contains("parseInclude"), "declares parseInclude");
        check(ms.contains("toBuildException"), "declares toBuildException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("eh"), "declares field eh");
        check(fs.contains("in"), "declares field in");
        check(fs.contains("xrc"), "declares field xrc");
        check(hasCtor(c, "org.xml.sax.InputSource", "org.xml.sax.ErrorHandler"), "declares ctor(org.xml.sax.InputSource,org.xml.sax.ErrorHandler)");
        check(hasCtor(c, "org.xml.sax.InputSource", "org.xml.sax.ErrorHandler", "com.sun.xml.internal.rngom.xml.sax.XMLReaderCreator"), "declares ctor(org.xml.sax.InputSource,org.xml.sax.ErrorHandler,com.sun.xml.internal.rngom.xml.sax.XMLReaderCreator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
