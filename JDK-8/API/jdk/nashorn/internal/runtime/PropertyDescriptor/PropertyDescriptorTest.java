/*
 * @test
 * @summary jdk.nashorn.internal.runtime.PropertyDescriptor conformance: hierarchy and declared members via reflection.
 * @run main PropertyDescriptorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PropertyDescriptorTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.PropertyDescriptor");
        check(c.getName().equals("jdk.nashorn.internal.runtime.PropertyDescriptor"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fillFrom"), "declares fillFrom");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("has"), "declares has");
        check(ms.contains("hasAndEquals"), "declares hasAndEquals");
        check(ms.contains("isConfigurable"), "declares isConfigurable");
        check(ms.contains("isEnumerable"), "declares isEnumerable");
        check(ms.contains("isWritable"), "declares isWritable");
        check(ms.contains("setConfigurable"), "declares setConfigurable");
        check(ms.contains("setEnumerable"), "declares setEnumerable");
        check(ms.contains("setGetter"), "declares setGetter");
        check(ms.contains("setSetter"), "declares setSetter");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("setWritable"), "declares setWritable");
        check(ms.contains("type"), "declares type");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACCESSOR"), "declares field ACCESSOR");
        check(fs.contains("CONFIGURABLE"), "declares field CONFIGURABLE");
        check(fs.contains("DATA"), "declares field DATA");
        check(fs.contains("ENUMERABLE"), "declares field ENUMERABLE");
        check(fs.contains("GENERIC"), "declares field GENERIC");
        check(fs.contains("GET"), "declares field GET");
        check(fs.contains("SET"), "declares field SET");
        check(fs.contains("VALUE"), "declares field VALUE");
        check(fs.contains("WRITABLE"), "declares field WRITABLE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
