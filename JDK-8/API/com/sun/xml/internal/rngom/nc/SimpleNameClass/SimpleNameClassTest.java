/*
 * @test
 * @summary com.sun.xml.internal.rngom.nc.SimpleNameClass conformance: hierarchy and declared members via reflection.
 * @run main SimpleNameClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SimpleNameClassTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.nc.SimpleNameClass");
        check(c.getName().equals("com.sun.xml.internal.rngom.nc.SimpleNameClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.rngom.nc.NameClass"), "superclass com.sun.xml.internal.rngom.nc.NameClass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("containsSpecificity"), "declares containsSpecificity");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isOpen"), "declares isOpen");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("name"), "declares field name");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String,java.lang.String)");
        check(hasCtor(c, "javax.xml.namespace.QName"), "declares ctor(javax.xml.namespace.QName)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
