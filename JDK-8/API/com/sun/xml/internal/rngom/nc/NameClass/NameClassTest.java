/*
 * @test
 * @summary com.sun.xml.internal.rngom.nc.NameClass conformance: hierarchy and declared members via reflection.
 * @run main NameClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NameClassTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.nc.NameClass");
        check(c.getName().equals("com.sun.xml.internal.rngom.nc.NameClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.ast.om.ParsedNameClass"), "implements com.sun.xml.internal.rngom.ast.om.ParsedNameClass");
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("containsSpecificity"), "declares containsSpecificity");
        check(ms.contains("hasOverlapWith"), "declares hasOverlapWith");
        check(ms.contains("isOpen"), "declares isOpen");
        check(ms.contains("listNames"), "declares listNames");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANY"), "declares field ANY");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("SPECIFICITY_ANY_NAME"), "declares field SPECIFICITY_ANY_NAME");
        check(fs.contains("SPECIFICITY_NAME"), "declares field SPECIFICITY_NAME");
        check(fs.contains("SPECIFICITY_NONE"), "declares field SPECIFICITY_NONE");
        check(fs.contains("SPECIFICITY_NS_NAME"), "declares field SPECIFICITY_NS_NAME");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
