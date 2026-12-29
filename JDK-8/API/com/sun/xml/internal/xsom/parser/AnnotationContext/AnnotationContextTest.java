/*
 * @test
 * @summary com.sun.xml.internal.xsom.parser.AnnotationContext conformance: hierarchy and declared members via reflection.
 * @run main AnnotationContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotationContextTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.parser.AnnotationContext");
        check(c.getName().equals("com.sun.xml.internal.xsom.parser.AnnotationContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRIBUTE_DECL"), "declares field ATTRIBUTE_DECL");
        check(fs.contains("ATTRIBUTE_GROUP"), "declares field ATTRIBUTE_GROUP");
        check(fs.contains("ATTRIBUTE_USE"), "declares field ATTRIBUTE_USE");
        check(fs.contains("COMPLEXTYPE_DECL"), "declares field COMPLEXTYPE_DECL");
        check(fs.contains("ELEMENT_DECL"), "declares field ELEMENT_DECL");
        check(fs.contains("IDENTITY_CONSTRAINT"), "declares field IDENTITY_CONSTRAINT");
        check(fs.contains("MODELGROUP"), "declares field MODELGROUP");
        check(fs.contains("MODELGROUP_DECL"), "declares field MODELGROUP_DECL");
        check(fs.contains("NOTATION"), "declares field NOTATION");
        check(fs.contains("PARTICLE"), "declares field PARTICLE");
        check(fs.contains("SCHEMA"), "declares field SCHEMA");
        check(fs.contains("SIMPLETYPE_DECL"), "declares field SIMPLETYPE_DECL");
        check(fs.contains("WILDCARD"), "declares field WILDCARD");
        check(fs.contains("XPATH"), "declares field XPATH");
        check(fs.contains("name"), "declares field name");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
