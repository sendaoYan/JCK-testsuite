/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CElementInfo conformance: hierarchy and declared members via reflection.
 * @run main CElementInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CElementInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CElementInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CElementInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.AbstractCElement"), "superclass com.sun.tools.internal.xjc.model.AbstractCElement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CClassInfoParent"), "implements com.sun.tools.internal.xjc.model.CClassInfoParent");
        check(in.contains("com.sun.tools.internal.xjc.model.nav.NType"), "implements com.sun.tools.internal.xjc.model.nav.NType");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.ElementInfo"), "implements com.sun.xml.internal.bind.v2.model.core.ElementInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getContentInMemoryType"), "declares getContentInMemoryType");
        check(ms.contains("getContentType"), "declares getContentType");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getOwnerPackage"), "declares getOwnerPackage");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSqueezedName"), "declares getSqueezedName");
        check(ms.contains("getSubstitutionHead"), "declares getSubstitutionHead");
        check(ms.contains("getSubstitutionMembers"), "declares getSubstitutionMembers");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hasClass"), "declares hasClass");
        check(ms.contains("initContentType"), "declares initContentType");
        check(ms.contains("isBoxedType"), "declares isBoxedType");
        check(ms.contains("setSubstitutionHead"), "declares setSubstitutionHead");
        check(ms.contains("shortName"), "declares shortName");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("className"), "declares field className");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("property"), "declares field property");
        check(fs.contains("squeezedName"), "declares field squeezedName");
        check(fs.contains("substitutionHead"), "declares field substitutionHead");
        check(fs.contains("substitutionMembers"), "declares field substitutionMembers");
        check(fs.contains("tagName"), "declares field tagName");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "javax.xml.namespace.QName", "com.sun.tools.internal.xjc.model.CClassInfoParent", "com.sun.tools.internal.xjc.model.TypeUse", "com.sun.xml.internal.xsom.XmlString", "com.sun.xml.internal.xsom.XSElementDecl", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator"), "declares ctor(com.sun.tools.internal.xjc.model.Model,javax.xml.namespace.QName,com.sun.tools.internal.xjc.model.CClassInfoParent,com.sun.tools.internal.xjc.model.TypeUse,com.sun.xml.internal.xsom.XmlString,com.sun.xml.internal.xsom.XSElementDecl,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator)");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "javax.xml.namespace.QName", "com.sun.tools.internal.xjc.model.CClassInfoParent", "java.lang.String", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator"), "declares ctor(com.sun.tools.internal.xjc.model.Model,javax.xml.namespace.QName,com.sun.tools.internal.xjc.model.CClassInfoParent,java.lang.String,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
