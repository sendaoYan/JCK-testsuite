/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement conformance: hierarchy and declared members via reflection.
 * @run main BIElementTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BIElementTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attribute"), "declares attribute");
        check(ms.contains("conversion"), "declares conversion");
        check(ms.contains("declareConstructors"), "declares declareConstructors");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getContents"), "declares getContents");
        check(ms.contains("getConversion"), "declares getConversion");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getRest"), "declares getRest");
        check(ms.contains("getSourceLocation"), "declares getSourceLocation");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isRoot"), "declares isRoot");
        check(ms.contains("name"), "declares name");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attributes"), "declares field attributes");
        check(fs.contains("className"), "declares field className");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("constructors"), "declares field constructors");
        check(fs.contains("contents"), "declares field contents");
        check(fs.contains("conversions"), "declares field conversions");
        check(fs.contains("e"), "declares field e");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("rest"), "declares field rest");
        check(hasCtor(c, "com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo", "org.w3c.dom.Element"), "declares ctor(com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo,org.w3c.dom.Element)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
