/*
 * @test
 * @summary sun.jvm.hotspot.jdi.SACoreAttachingConnector conformance: hierarchy and declared members via reflection.
 * @run main SACoreAttachingConnectorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SACoreAttachingConnectorTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.SACoreAttachingConnector");
        check(c.getName().equals("sun.jvm.hotspot.jdi.SACoreAttachingConnector"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.ConnectorImpl"), "superclass sun.jvm.hotspot.jdi.ConnectorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.connect.AttachingConnector"), "implements com.sun.jdi.connect.AttachingConnector");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("checkCoreAttach"), "declares checkCoreAttach");
        check(ms.contains("createVirtualMachine"), "declares createVirtualMachine");
        check(ms.contains("description"), "declares description");
        check(ms.contains("name"), "declares name");
        check(ms.contains("transport"), "declares transport");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARG_COREFILE"), "declares field ARG_COREFILE");
        check(fs.contains("ARG_JAVA_EXECUTABLE"), "declares field ARG_JAVA_EXECUTABLE");
        check(fs.contains("transport"), "declares field transport");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.jdi.VirtualMachineManagerService"), "declares ctor(com.sun.tools.jdi.VirtualMachineManagerService)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
