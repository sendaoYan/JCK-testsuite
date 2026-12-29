/*
 * @test
 * @summary sun.jvm.hotspot.opto.JVMState conformance: hierarchy and declared members via reflection.
 * @run main JVMStateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JVMStateTest {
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
        Class<?> c = load("sun.jvm.hotspot.opto.JVMState");
        check(c.getName().equals("sun.jvm.hotspot.opto.JVMState"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bci"), "declares bci");
        check(ms.contains("caller"), "declares caller");
        check(ms.contains("create"), "declares create");
        check(ms.contains("depth"), "declares depth");
        check(ms.contains("dumpSpec"), "declares dumpSpec");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("method"), "declares method");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bciField"), "declares field bciField");
        check(fs.contains("callerField"), "declares field callerField");
        check(fs.contains("depthField"), "declares field depthField");
        check(fs.contains("endoffField"), "declares field endoffField");
        check(fs.contains("locoffField"), "declares field locoffField");
        check(fs.contains("mapField"), "declares field mapField");
        check(fs.contains("methodField"), "declares field methodField");
        check(fs.contains("monoffField"), "declares field monoffField");
        check(fs.contains("scloffField"), "declares field scloffField");
        check(fs.contains("spField"), "declares field spField");
        check(fs.contains("stkoffField"), "declares field stkoffField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
