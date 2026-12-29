/*
 * @test
 * @summary com.sun.tools.internal.xjc.generator.bean.PackageOutlineImpl conformance: hierarchy and declared members via reflection.
 * @run main PackageOutlineImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PackageOutlineImplTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.generator.bean.PackageOutlineImpl");
        check(c.getName().equals("com.sun.tools.internal.xjc.generator.bean.PackageOutlineImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.outline.PackageOutline"), "implements com.sun.tools.internal.xjc.outline.PackageOutline");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("calcDefaultValues"), "declares calcDefaultValues");
        check(ms.contains("countURI"), "declares countURI");
        check(ms.contains("getAttributeFormDefault"), "declares getAttributeFormDefault");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getElementFormDefault"), "declares getElementFormDefault");
        check(ms.contains("getFormDefault"), "declares getFormDefault");
        check(ms.contains("getMostUsedNamespaceURI"), "declares getMostUsedNamespaceURI");
        check(ms.contains("getMostUsedURI"), "declares getMostUsedURI");
        check(ms.contains("objectFactory"), "declares objectFactory");
        check(ms.contains("objectFactoryGenerator"), "declares objectFactoryGenerator");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_model"), "declares field _model");
        check(fs.contains("_package"), "declares field _package");
        check(fs.contains("attributeFormDefault"), "declares field attributeFormDefault");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("classesView"), "declares field classesView");
        check(fs.contains("elementFormDefault"), "declares field elementFormDefault");
        check(fs.contains("mostUsedNamespaceURI"), "declares field mostUsedNamespaceURI");
        check(fs.contains("objectFactoryGenerator"), "declares field objectFactoryGenerator");
        check(fs.contains("propUriCountMap"), "declares field propUriCountMap");
        check(fs.contains("uriCountMap"), "declares field uriCountMap");
        check(hasCtor(c, "com.sun.tools.internal.xjc.generator.bean.BeanGenerator", "com.sun.tools.internal.xjc.model.Model", "com.sun.codemodel.internal.JPackage"), "declares ctor(com.sun.tools.internal.xjc.generator.bean.BeanGenerator,com.sun.tools.internal.xjc.model.Model,com.sun.codemodel.internal.JPackage)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
