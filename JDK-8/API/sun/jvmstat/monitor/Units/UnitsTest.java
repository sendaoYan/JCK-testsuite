/*
 * @test
 * @summary sun.jvmstat.monitor.Units conformance: hierarchy and declared members via reflection.
 * @run main UnitsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnitsTest {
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
        Class<?> c = load("sun.jvmstat.monitor.Units");
        check(c.getName().equals("sun.jvmstat.monitor.Units"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("intValue"), "declares intValue");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toUnits"), "declares toUnits");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BYTES"), "declares field BYTES");
        check(fs.contains("EVENTS"), "declares field EVENTS");
        check(fs.contains("HERTZ"), "declares field HERTZ");
        check(fs.contains("INVALID"), "declares field INVALID");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("NUNITS"), "declares field NUNITS");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("TICKS"), "declares field TICKS");
        check(fs.contains("map"), "declares field map");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
