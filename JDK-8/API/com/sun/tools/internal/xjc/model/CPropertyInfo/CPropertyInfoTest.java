/*
 * @test
 * @summary com.sun.tools.internal.xjc.model.CPropertyInfo conformance: hierarchy and declared members via reflection.
 * @run main CPropertyInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CPropertyInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.model.CPropertyInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.model.CPropertyInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.model.CCustomizable"), "implements com.sun.tools.internal.xjc.model.CCustomizable");
        check(in.contains("com.sun.xml.internal.bind.v2.model.core.PropertyInfo"), "implements com.sun.xml.internal.bind.v2.model.core.PropertyInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("collectElementNames"), "declares collectElementNames");
        check(ms.contains("displayName"), "declares displayName");
        check(ms.contains("getAdapter"), "declares getAdapter");
        check(ms.contains("getCustomizations"), "declares getCustomizations");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSchemaComponent"), "declares getSchemaComponent");
        check(ms.contains("hasAnnotation"), "declares hasAnnotation");
        check(ms.contains("inlineBinaryData"), "declares inlineBinaryData");
        check(ms.contains("isCollection"), "declares isCollection");
        check(ms.contains("isOptionalPrimitive"), "declares isOptionalPrimitive");
        check(ms.contains("isUnboxable"), "declares isUnboxable");
        check(ms.contains("needsExplicitTypeName"), "declares needsExplicitTypeName");
        check(ms.contains("parent"), "declares parent");
        check(ms.contains("readAnnotation"), "declares readAnnotation");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setParent"), "declares setParent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseType"), "declares field baseType");
        check(fs.contains("customizations"), "declares field customizations");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("inlineBinaryData"), "declares field inlineBinaryData");
        check(fs.contains("isCollection"), "declares field isCollection");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("privateName"), "declares field privateName");
        check(fs.contains("publicName"), "declares field publicName");
        check(fs.contains("realization"), "declares field realization");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c, "java.lang.String", "boolean", "com.sun.xml.internal.xsom.XSComponent", "com.sun.tools.internal.xjc.model.CCustomizations", "org.xml.sax.Locator"), "declares ctor(java.lang.String,boolean,com.sun.xml.internal.xsom.XSComponent,com.sun.tools.internal.xjc.model.CCustomizations,org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
