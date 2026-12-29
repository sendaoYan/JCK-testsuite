/*
 * @test
 * @summary jdk.nashorn.internal.objects.DataPropertyDescriptor conformance: hierarchy and declared members via reflection.
 * @run main DataPropertyDescriptorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DataPropertyDescriptorTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.DataPropertyDescriptor");
        check(c.getName().equals("jdk.nashorn.internal.objects.DataPropertyDescriptor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.PropertyDescriptor"), "implements jdk.nashorn.internal.runtime.PropertyDescriptor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("G$configurable"), "declares G$configurable");
        check(ms.contains("G$enumerable"), "declares G$enumerable");
        check(ms.contains("G$value"), "declares G$value");
        check(ms.contains("G$writable"), "declares G$writable");
        check(ms.contains("S$configurable"), "declares S$configurable");
        check(ms.contains("S$enumerable"), "declares S$enumerable");
        check(ms.contains("S$value"), "declares S$value");
        check(ms.contains("S$writable"), "declares S$writable");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("fillFrom"), "declares fillFrom");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("hasAndEquals"), "declares hasAndEquals");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isConfigurable"), "declares isConfigurable");
        check(ms.contains("isEnumerable"), "declares isEnumerable");
        check(ms.contains("isWritable"), "declares isWritable");
        check(ms.contains("setConfigurable"), "declares setConfigurable");
        check(ms.contains("setEnumerable"), "declares setEnumerable");
        check(ms.contains("setGetter"), "declares setGetter");
        check(ms.contains("setSetter"), "declares setSetter");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("setWritable"), "declares setWritable");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("type"), "declares type");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("configurable"), "declares field configurable");
        check(fs.contains("enumerable"), "declares field enumerable");
        check(fs.contains("value"), "declares field value");
        check(fs.contains("writable"), "declares field writable");
        check(hasCtor(c, "boolean", "boolean", "boolean", "java.lang.Object", "jdk.nashorn.internal.objects.Global"), "declares ctor(boolean,boolean,boolean,java.lang.Object,jdk.nashorn.internal.objects.Global)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
