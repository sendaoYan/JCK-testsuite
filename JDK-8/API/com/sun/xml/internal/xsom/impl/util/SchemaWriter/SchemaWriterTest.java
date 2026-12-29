/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.util.SchemaWriter conformance: hierarchy and declared members via reflection.
 * @run main SchemaWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaWriterTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.util.SchemaWriter");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.util.SchemaWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor"), "implements com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor");
        check(in.contains("com.sun.xml.internal.xsom.visitor.XSVisitor"), "implements com.sun.xml.internal.xsom.visitor.XSVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotation"), "declares annotation");
        check(ms.contains("attGroupDecl"), "declares attGroupDecl");
        check(ms.contains("attributeDecl"), "declares attributeDecl");
        check(ms.contains("attributeUse"), "declares attributeUse");
        check(ms.contains("checkError"), "declares checkError");
        check(ms.contains("complexType"), "declares complexType");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("dumpComplexTypeAttribute"), "declares dumpComplexTypeAttribute");
        check(ms.contains("dumpRef"), "declares dumpRef");
        check(ms.contains("elementDecl"), "declares elementDecl");
        check(ms.contains("empty"), "declares empty");
        check(ms.contains("facet"), "declares facet");
        check(ms.contains("identityConstraint"), "declares identityConstraint");
        check(ms.contains("listSimpleType"), "declares listSimpleType");
        check(ms.contains("modelGroup"), "declares modelGroup");
        check(ms.contains("modelGroupDecl"), "declares modelGroupDecl");
        check(ms.contains("notation"), "declares notation");
        check(ms.contains("particle"), "declares particle");
        check(ms.contains("println"), "declares println");
        check(ms.contains("restrictionSimpleType"), "declares restrictionSimpleType");
        check(ms.contains("schema"), "declares schema");
        check(ms.contains("simpleType"), "declares simpleType");
        check(ms.contains("unionSimpleType"), "declares unionSimpleType");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("wildcard"), "declares wildcard");
        check(ms.contains("xpath"), "declares xpath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("WILDCARD_NS"), "declares field WILDCARD_NS");
        check(fs.contains("hadError"), "declares field hadError");
        check(fs.contains("indent"), "declares field indent");
        check(fs.contains("out"), "declares field out");
        check(hasCtor(c, "java.io.Writer"), "declares ctor(java.io.Writer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
