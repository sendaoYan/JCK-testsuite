/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaFactoryImpl conformance: hierarchy and declared members via reflection.
 * @run main JSJavaFactoryImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaFactoryImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaFactoryImpl");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaFactoryImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "implements sun.jvm.hotspot.utilities.soql.JSJavaFactory");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getSymbol"), "declares getSymbol");
        check(ms.contains("javaLangClass"), "declares javaLangClass");
        check(ms.contains("javaLangString"), "declares javaLangString");
        check(ms.contains("javaLangThread"), "declares javaLangThread");
        check(ms.contains("newJSJavaField"), "declares newJSJavaField");
        check(ms.contains("newJSJavaFrame"), "declares newJSJavaFrame");
        check(ms.contains("newJSJavaHeap"), "declares newJSJavaHeap");
        check(ms.contains("newJSJavaKlass"), "declares newJSJavaKlass");
        check(ms.contains("newJSJavaMethod"), "declares newJSJavaMethod");
        check(ms.contains("newJSJavaObject"), "declares newJSJavaObject");
        check(ms.contains("newJSJavaThread"), "declares newJSJavaThread");
        check(ms.contains("newJSJavaVM"), "declares newJSJavaVM");
        check(ms.contains("newJSJavaWrapper"), "declares newJSJavaWrapper");
        check(ms.contains("newJSList"), "declares newJSList");
        check(ms.contains("newJSMap"), "declares newJSMap");
        check(ms.contains("newJavaInstance"), "declares newJavaInstance");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("javaLangClass"), "declares field javaLangClass");
        check(fs.contains("javaLangString"), "declares field javaLangString");
        check(fs.contains("javaLangThread"), "declares field javaLangThread");
        check(fs.contains("om"), "declares field om");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
