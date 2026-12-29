/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.SimpleTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main SimpleTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleTypeImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.SimpleTypeImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.SimpleTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.DeclarationImpl"), "superclass com.sun.xml.internal.xsom.impl.DeclarationImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSSimpleType"), "implements com.sun.xml.internal.xsom.XSSimpleType");
        check(in.contains("com.sun.xml.internal.xsom.impl.ContentTypeImpl"), "implements com.sun.xml.internal.xsom.impl.ContentTypeImpl");
        check(in.contains("com.sun.xml.internal.xsom.impl.Ref$SimpleType"), "implements com.sun.xml.internal.xsom.impl.Ref$SimpleType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asComplexType"), "declares asComplexType");
        check(ms.contains("asEmpty"), "declares asEmpty");
        check(ms.contains("asList"), "declares asList");
        check(ms.contains("asParticle"), "declares asParticle");
        check(ms.contains("asRestriction"), "declares asRestriction");
        check(ms.contains("asSimpleType"), "declares asSimpleType");
        check(ms.contains("asUnion"), "declares asUnion");
        check(ms.contains("getBaseListType"), "declares getBaseListType");
        check(ms.contains("getBaseType"), "declares getBaseType");
        check(ms.contains("getBaseUnionType"), "declares getBaseUnionType");
        check(ms.contains("getContentType"), "declares getContentType");
        check(ms.contains("getDerivationMethod"), "declares getDerivationMethod");
        check(ms.contains("getRedefinedBy"), "declares getRedefinedBy");
        check(ms.contains("getRedefinedCount"), "declares getRedefinedCount");
        check(ms.contains("getSimpleBaseType"), "declares getSimpleBaseType");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isComplexType"), "declares isComplexType");
        check(ms.contains("isDerivedFrom"), "declares isDerivedFrom");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isList"), "declares isList");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isRestriction"), "declares isRestriction");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("isUnion"), "declares isUnion");
        check(ms.contains("listSubstitutables"), "declares listSubstitutables");
        check(ms.contains("redefine"), "declares redefine");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseType"), "declares field baseType");
        check(fs.contains("finalSet"), "declares field finalSet");
        check(fs.contains("redefinedBy"), "declares field redefinedBy");
        check(fs.contains("redefiningCount"), "declares field redefiningCount");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "java.lang.String", "boolean", "java.util.Set", "com.sun.xml.internal.xsom.impl.Ref$SimpleType"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,java.lang.String,boolean,java.util.Set,com.sun.xml.internal.xsom.impl.Ref$SimpleType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
