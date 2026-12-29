/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.IdentityConstraintImpl conformance: hierarchy and declared members via reflection.
 * @run main IdentityConstraintImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IdentityConstraintImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.IdentityConstraintImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.IdentityConstraintImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.ComponentImpl"), "superclass com.sun.xml.internal.xsom.impl.ComponentImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSIdentityConstraint"), "implements com.sun.xml.internal.xsom.XSIdentityConstraint");
        check(in.contains("com.sun.xml.internal.xsom.impl.Ref$IdentityConstraint"), "implements com.sun.xml.internal.xsom.impl.Ref$IdentityConstraint");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getCategory"), "declares getCategory");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getReferencedKey"), "declares getReferencedKey");
        check(ms.contains("getSelector"), "declares getSelector");
        check(ms.contains("getTargetNamespace"), "declares getTargetNamespace");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("category"), "declares field category");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("refer"), "declares field refer");
        check(fs.contains("selector"), "declares field selector");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "short", "java.lang.String", "com.sun.xml.internal.xsom.impl.XPathImpl", "java.util.List", "com.sun.xml.internal.xsom.impl.Ref$IdentityConstraint"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,short,java.lang.String,com.sun.xml.internal.xsom.impl.XPathImpl,java.util.List,com.sun.xml.internal.xsom.impl.Ref$IdentityConstraint)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
