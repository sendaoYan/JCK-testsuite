/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CClassInfo conformance: hierarchy and declared members via reflection.
 * @run main CClassInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CClassInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CClassInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CClassInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.model.AbstractCElement"), "superclass com.sun.tools.internal.xjc.model.AbstractCElement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CClass"), "implements com.sun.tools.internal.xjc.model.CClass");
        check(in.contains("com.sun.tools.internal.xjc.model.CClassInfoParent"), "implements com.sun.tools.internal.xjc.model.CClassInfoParent");
        check(in.contains("com.sun.tools.internal.xjc.model.nav.NClass"), "implements com.sun.tools.internal.xjc.model.nav.NClass");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.ClassInfo"), "implements com.sun.xml.internal.bind.v2.model.core.ClassInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_implements"), "declares _implements");
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addConstructor"), "declares addConstructor");
        check(ms.contains("addProperty"), "declares addProperty");
        check(ms.contains("asElement"), "declares asElement");
        check(ms.contains("declaresAttributeWildcard"), "declares declaresAttributeWildcard");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getBaseClass"), "declares getBaseClass");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getConstructors"), "declares getConstructors");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getInfo"), "declares getInfo");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOwnerPackage"), "declares getOwnerPackage");
        check(ms.contains("getProperties"), "declares getProperties");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("getRefBaseClass"), "declares getRefBaseClass");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSqueezedName"), "declares getSqueezedName");
        check(ms.contains("getSubstitutionHead"), "declares getSubstitutionHead");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("getUserSpecifiedImplClass"), "declares getUserSpecifiedImplClass");
        check(ms.contains("hasAttributeWildcard"), "declares hasAttributeWildcard");
        check(ms.contains("hasProperties"), "declares hasProperties");
        check(ms.contains("hasSubClasses"), "declares hasSubClasses");
        check(ms.contains("hasValueProperty"), "declares hasValueProperty");
        check(ms.contains("inheritsAttributeWildcard"), "declares inheritsAttributeWildcard");
        check(ms.contains("isBoxedType"), "declares isBoxedType");
        check(ms.contains("isElement"), "declares isElement");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isOrdered"), "declares isOrdered");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("listSubclasses"), "declares listSubclasses");
        check(ms.contains("parent"), "declares parent");
        check(ms.contains("setBaseClass"), "declares setBaseClass");
        check(ms.contains("setOrdered"), "declares setOrdered");
        check(ms.contains("setUserSpecifiedImplClass"), "declares setUserSpecifiedImplClass");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toType"), "declares toType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_implements"), "declares field _implements");
        check(fs.contains("baseClass"), "declares field baseClass");
        check(fs.contains("calcSqueezedName"), "declares field calcSqueezedName");
        check(fs.contains("constructors"), "declares field constructors");
        check(fs.contains("elementName"), "declares field elementName");
        check(fs.contains("firstSubclass"), "declares field firstSubclass");
        check(fs.contains("hasAttributeWildcard"), "declares field hasAttributeWildcard");
        check(fs.contains("implClass"), "declares field implClass");
        check(fs.contains("isOrdered"), "declares field isOrdered");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("nextSibling"), "declares field nextSibling");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("properties"), "declares field properties");
        check(fs.contains("shortName"), "declares field shortName");
        check(fs.contains("squeezedName"), "declares field squeezedName");
        check(fs.contains("typeName"), "declares field typeName");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.codemodel.internal.JCodeModel", "java.lang.String", "org.xml.sax.Locator", "javax.xml.namespace.QName", "javax.xml.namespace.QName", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.codemodel.internal.JCodeModel,java.lang.String,org.xml.sax.Locator,javax.xml.namespace.QName,javax.xml.namespace.QName,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations)");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.codemodel.internal.JPackage", "java.lang.String", "org.xml.sax.Locator", "javax.xml.namespace.QName", "javax.xml.namespace.QName", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.codemodel.internal.JPackage,java.lang.String,org.xml.sax.Locator,javax.xml.namespace.QName,javax.xml.namespace.QName,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations)");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "com.sun.tools.internal.xjc.model.CClassInfoParent", "java.lang.String", "org.xml.sax.Locator", "javax.xml.namespace.QName", "javax.xml.namespace.QName", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations"), "declares ctor(com.sun.tools.internal.xjc.model.Model,com.sun.tools.internal.xjc.model.CClassInfoParent,java.lang.String,org.xml.sax.Locator,javax.xml.namespace.QName,javax.xml.namespace.QName,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
