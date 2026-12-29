/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo conformance: hierarchy and declared members via reflection.
 * @run main BindInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BindInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("conversion"), "declares conversion");
        check(ms.contains("element"), "declares element");
        check(ms.contains("elements"), "declares elements");
        check(ms.contains("getGlobalCustomizations"), "declares getGlobalCustomizations");
        check(ms.contains("getOption"), "declares getOption");
        check(ms.contains("getSerialVersionUID"), "declares getSerialVersionUID");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("getSuperInterface"), "declares getSuperInterface");
        check(ms.contains("getTargetPackage"), "declares getTargetPackage");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("parse"), "declares parse");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("XJC_NS"), "declares field XJC_NS");
        check(fs.contains("bindingFileSchema"), "declares field bindingFileSchema");
        check(fs.contains("classFactory"), "declares field classFactory");
        check(fs.contains("codeModel"), "declares field codeModel");
        check(fs.contains("conversions"), "declares field conversions");
        check(fs.contains("defaultPackage"), "declares field defaultPackage");
        check(fs.contains("dom"), "declares field dom");
        check(fs.contains("elements"), "declares field elements");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("model"), "declares field model");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "org.w3c.dom.Document", "com.sun.tools.internal.xjc.ErrorReceiver"), "declares ctor(com.sun.tools.internal.xjc.model.Model,org.w3c.dom.Document,com.sun.tools.internal.xjc.ErrorReceiver)");
        check(hasCtor(c, "com.sun.tools.internal.xjc.model.Model", "org.xml.sax.InputSource", "com.sun.tools.internal.xjc.ErrorReceiver"), "declares ctor(com.sun.tools.internal.xjc.model.Model,org.xml.sax.InputSource,com.sun.tools.internal.xjc.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
