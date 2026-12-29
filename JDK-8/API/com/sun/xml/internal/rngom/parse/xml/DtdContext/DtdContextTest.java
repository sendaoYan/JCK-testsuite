/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.xml.DtdContext conformance: hierarchy and declared members via reflection.
 * @run main DtdContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DtdContextTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.xml.DtdContext");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.xml.DtdContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("org.relaxng.datatype.ValidationContext"), "implements org.relaxng.datatype.ValidationContext");
        check(in.contains("org.xml.sax.DTDHandler"), "implements org.xml.sax.DTDHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clearDtdContext"), "declares clearDtdContext");
        check(ms.contains("isNotation"), "declares isNotation");
        check(ms.contains("isUnparsedEntity"), "declares isUnparsedEntity");
        check(ms.contains("notationDecl"), "declares notationDecl");
        check(ms.contains("unparsedEntityDecl"), "declares unparsedEntityDecl");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("notationTable"), "declares field notationTable");
        check(fs.contains("unparsedEntityTable"), "declares field unparsedEntityTable");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.xml.internal.rngom.parse.xml.DtdContext"), "declares ctor(com.sun.xml.internal.rngom.parse.xml.DtdContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
