/*
 * @test
 * @summary com.sun.jdi.ObjectReference conformance: hierarchy and declared members via reflection.
 * @run main ObjectReferenceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectReferenceTest {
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
        Class<?> c = load("com.sun.jdi.ObjectReference");
        check(c.getName().equals("com.sun.jdi.ObjectReference"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Value"), "implements com.sun.jdi.Value");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("disableCollection"), "declares disableCollection");
        check(ms.contains("enableCollection"), "declares enableCollection");
        check(ms.contains("entryCount"), "declares entryCount");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("invokeMethod"), "declares invokeMethod");
        check(ms.contains("isCollected"), "declares isCollected");
        check(ms.contains("owningThread"), "declares owningThread");
        check(ms.contains("referenceType"), "declares referenceType");
        check(ms.contains("referringObjects"), "declares referringObjects");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("uniqueID"), "declares uniqueID");
        check(ms.contains("waitingThreads"), "declares waitingThreads");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INVOKE_NONVIRTUAL"), "declares field INVOKE_NONVIRTUAL");
        check(fs.contains("INVOKE_SINGLE_THREADED"), "declares field INVOKE_SINGLE_THREADED");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
