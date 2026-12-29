/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CClassRef conformance: hierarchy and declared members via reflection.
 * @run main CClassRefTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CClassRefTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CClassRef");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CClassRef"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.AbstractCElement"), "superclass com.sun.tools.internal.xjc.model.AbstractCElement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CClass"), "implements com.sun.tools.internal.xjc.model.CClass");
        check(in.contains("com.sun.tools.internal.xjc.model.nav.NClass"), "implements com.sun.tools.internal.xjc.model.nav.NClass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSubstitutionHead"), "declares getSubstitutionHead");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isBoxedType"), "declares isBoxedType");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("setAbstract"), "declares setAbstract");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("fullyQualifiedClassName"), "declares field fullyQualifiedClassName");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass,com.sun.tools.internal.xjc.model.CCustomizations)");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnum", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnum,com.sun.tools.internal.xjc.model.CCustomizations)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
