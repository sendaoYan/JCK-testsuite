/*
 * @test
 * @summary com.sun.xml.internal.dtdparser.Resolver conformance: hierarchy and declared members via reflection.
 * @run main ResolverTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ResolverTest {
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
        Class<?> c = load("com.sun.xml.internal.dtdparser.Resolver");
        check(c.getName().equals("com.sun.xml.internal.dtdparser.Resolver"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("org.xml.sax.EntityResolver"), "implements org.xml.sax.EntityResolver");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createInputSource"), "declares createInputSource");
        check(ms.contains("isIgnoringMIME"), "declares isIgnoringMIME");
        check(ms.contains("mapResource"), "declares mapResource");
        check(ms.contains("name2uri"), "declares name2uri");
        check(ms.contains("registerCatalogEntry"), "declares registerCatalogEntry");
        check(ms.contains("resolveEntity"), "declares resolveEntity");
        check(ms.contains("setIgnoringMIME"), "declares setIgnoringMIME");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("id2loader"), "declares field id2loader");
        check(fs.contains("id2resource"), "declares field id2resource");
        check(fs.contains("id2uri"), "declares field id2uri");
        check(fs.contains("ignoringMIME"), "declares field ignoringMIME");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
