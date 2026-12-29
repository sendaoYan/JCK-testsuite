/*
 * @test
 * @summary com.sun.tools.jdi.ThreadGroupReferenceImpl conformance: hierarchy and declared members via reflection.
 * @run main ThreadGroupReferenceImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThreadGroupReferenceImplTest {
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
        Class<?> c = load("com.sun.tools.jdi.ThreadGroupReferenceImpl");
        check(c.getName().equals("com.sun.tools.jdi.ThreadGroupReferenceImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ObjectReferenceImpl"), "superclass com.sun.tools.jdi.ObjectReferenceImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ThreadGroupReference"), "implements com.sun.jdi.ThreadGroupReference");
        check(in.contains("com.sun.tools.jdi.VMListener"), "implements com.sun.tools.jdi.VMListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("description"), "declares description");
        check(ms.contains("kids"), "declares kids");
        check(ms.contains("name"), "declares name");
        check(ms.contains("newCache"), "declares newCache");
        check(ms.contains("parent"), "declares parent");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("threadGroups"), "declares threadGroups");
        check(ms.contains("threads"), "declares threads");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeValueKey"), "declares typeValueKey");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("name"), "declares field name");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("triedParent"), "declares field triedParent");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
