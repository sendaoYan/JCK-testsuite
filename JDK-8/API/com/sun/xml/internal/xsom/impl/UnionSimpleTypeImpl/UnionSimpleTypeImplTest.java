/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.UnionSimpleTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main UnionSimpleTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnionSimpleTypeImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.UnionSimpleTypeImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.UnionSimpleTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.SimpleTypeImpl"), "superclass com.sun.xml.internal.xsom.impl.SimpleTypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSUnionSimpleType"), "implements com.sun.xml.internal.xsom.XSUnionSimpleType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asUnion"), "declares asUnion");
        check(ms.contains("getBaseUnionType"), "declares getBaseUnionType");
        check(ms.contains("getFacet"), "declares getFacet");
        check(ms.contains("getFacets"), "declares getFacets");
        check(ms.contains("getMember"), "declares getMember");
        check(ms.contains("getMemberSize"), "declares getMemberSize");
        check(ms.contains("getPrimitiveType"), "declares getPrimitiveType");
        check(ms.contains("getVariety"), "declares getVariety");
        check(ms.contains("isUnion"), "declares isUnion");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("memberTypes"), "declares field memberTypes");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "java.lang.String", "boolean", "java.util.Set", "[Lcom.sun.xml.internal.xsom.impl.Ref$SimpleType;"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,java.lang.String,boolean,java.util.Set,[Lcom.sun.xml.internal.xsom.impl.Ref$SimpleType;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
