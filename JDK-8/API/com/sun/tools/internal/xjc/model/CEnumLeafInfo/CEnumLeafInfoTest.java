/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CEnumLeafInfo conformance: hierarchy and declared members via reflection.
 * @run main CEnumLeafInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CEnumLeafInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CEnumLeafInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CEnumLeafInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CNonElement"), "implements com.sun.tools.internal.xjc.model.CNonElement");
        check(in.contains("com.sun.tools.internal.xjc.model.nav.NClass"), "implements com.sun.tools.internal.xjc.model.nav.NClass");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.EnumLeafInfo"), "implements com.sun.xml.internal.bind.v2.model.core.EnumLeafInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asElement"), "declares asElement");
        check(ms.contains("canBeReferencedByIDREF"), "declares canBeReferencedByIDREF");
        check(ms.contains("createConstant"), "declares createConstant");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getAdapterUse"), "declares getAdapterUse");
        check(ms.contains("getBaseType"), "declares getBaseType");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getCustomizations"), "declares getCustomizations");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getExpectedMimeType"), "declares getExpectedMimeType");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getSchemaComponent"), "declares getSchemaComponent");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getUpstream"), "declares getUpstream");
        check(ms.contains("idUse"), "declares idUse");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isBoxedType"), "declares isBoxedType");
        check(ms.contains("isCollection"), "declares isCollection");
        check(ms.contains("isElement"), "declares isElement");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("needsValueField"), "declares needsValueField");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("base"), "declares field base");
        check(fs.contains("customizations"), "declares field customizations");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("members"), "declares field members");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("shortName"), "declares field shortName");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("sourceLocator"), "declares field sourceLocator");
        check(fs.contains("typeName"), "declares field typeName");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "javax.xml.namespace.QName", "com.sun.tools.internal.xjc.model.CClassInfoParent", "java.lang.String", "com.sun.tools.internal.xjc.model.CNonElement", "java.util.Collection", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator"), "declares ctor(com.sun.tools.internal.xjc.model.Model,javax.xml.namespace.QName,com.sun.tools.internal.xjc.model.CClassInfoParent,java.lang.String,com.sun.tools.internal.xjc.model.CNonElement,java.util.Collection,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
