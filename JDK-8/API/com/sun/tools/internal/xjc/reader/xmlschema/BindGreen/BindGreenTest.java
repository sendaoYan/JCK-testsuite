/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.BindGreen conformance: hierarchy and declared members via reflection.
 * @run main BindGreenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BindGreenTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.BindGreen");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.BindGreen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.ColorBinder"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.ColorBinder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attContainer"), "declares attContainer");
        check(ms.contains("attGroupDecl"), "declares attGroupDecl");
        check(ms.contains("attributeDecl"), "declares attributeDecl");
        check(ms.contains("attributeUse"), "declares attributeUse");
        check(ms.contains("complexType"), "declares complexType");
        check(ms.contains("elementDecl"), "declares elementDecl");
        check(ms.contains("empty"), "declares empty");
        check(ms.contains("modelGroup"), "declares modelGroup");
        check(ms.contains("modelGroupDecl"), "declares modelGroupDecl");
        check(ms.contains("particle"), "declares particle");
        check(ms.contains("simpleType"), "declares simpleType");
        check(ms.contains("wildcard"), "declares wildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ctBuilder"), "declares field ctBuilder");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
