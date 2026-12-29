/*
 * @test
 * @summary sun.jvm.hotspot.runtime.ObjectMonitor conformance: hierarchy and declared members via reflection.
 * @run main ObjectMonitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectMonitorTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.ObjectMonitor");
        check(c.getName().equals("sun.jvm.hotspot.runtime.ObjectMonitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("contentions"), "declares contentions");
        check(ms.contains("count"), "declares count");
        check(ms.contains("freeNext"), "declares freeNext");
        check(ms.contains("header"), "declares header");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isEntered"), "declares isEntered");
        check(ms.contains("object"), "declares object");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("recursions"), "declares recursions");
        check(ms.contains("waiters"), "declares waiters");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FreeNextFieldOffset"), "declares field FreeNextFieldOffset");
        check(fs.contains("countField"), "declares field countField");
        check(fs.contains("headerFieldOffset"), "declares field headerFieldOffset");
        check(fs.contains("heap"), "declares field heap");
        check(fs.contains("objectFieldOffset"), "declares field objectFieldOffset");
        check(fs.contains("ownerFieldOffset"), "declares field ownerFieldOffset");
        check(fs.contains("recursionsField"), "declares field recursionsField");
        check(fs.contains("waitersField"), "declares field waitersField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
