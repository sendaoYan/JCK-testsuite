/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIAttribute conformance: hierarchy and declared members via reflection.
 * @run main BIAttributeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BIAttributeTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIAttribute");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIAttribute"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getConversion"), "declares getConversion");
        check(ms.contains("getPropertyName"), "declares getPropertyName");
        check(ms.contains("getRealization"), "declares getRealization");
        check(ms.contains("name"), "declares name");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("element"), "declares field element");
        check(fs.contains("parent"), "declares field parent");
        check(hasCtor(c, "com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement", "org.w3c.dom.Element"), "declares ctor(com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement,org.w3c.dom.Element)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
