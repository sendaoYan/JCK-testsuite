/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.taglets.SimpleTaglet conformance: hierarchy and declared members via reflection.
 * @run main SimpleTagletTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleTagletTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.taglets.SimpleTaglet");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.taglets.SimpleTaglet"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet"), "superclass com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet"), "implements com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getTagletOutput"), "declares getTagletOutput");
        check(ms.contains("inConstructor"), "declares inConstructor");
        check(ms.contains("inField"), "declares inField");
        check(ms.contains("inMethod"), "declares inMethod");
        check(ms.contains("inOverview"), "declares inOverview");
        check(ms.contains("inPackage"), "declares inPackage");
        check(ms.contains("inType"), "declares inType");
        check(ms.contains("inherit"), "declares inherit");
        check(ms.contains("isInlineTag"), "declares isInlineTag");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALL"), "declares field ALL");
        check(fs.contains("CONSTRUCTOR"), "declares field CONSTRUCTOR");
        check(fs.contains("EXCLUDED"), "declares field EXCLUDED");
        check(fs.contains("FIELD"), "declares field FIELD");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("OVERVIEW"), "declares field OVERVIEW");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("TYPE"), "declares field TYPE");
        check(fs.contains("header"), "declares field header");
        check(fs.contains("locations"), "declares field locations");
        check(fs.contains("tagName"), "declares field tagName");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
