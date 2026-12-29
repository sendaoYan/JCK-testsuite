/*
 * @test
 * @summary com.sun.tools.attach.VirtualMachine conformance: hierarchy and declared members via reflection.
 * @run main VirtualMachineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VirtualMachineTest {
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
        Class<?> c = load("com.sun.tools.attach.VirtualMachine");
        check(c.getName().equals("com.sun.tools.attach.VirtualMachine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAgentProperties"), "declares getAgentProperties");
        check(ms.contains("getSystemProperties"), "declares getSystemProperties");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("id"), "declares id");
        check(ms.contains("list"), "declares list");
        check(ms.contains("loadAgent"), "declares loadAgent");
        check(ms.contains("loadAgentLibrary"), "declares loadAgentLibrary");
        check(ms.contains("loadAgentPath"), "declares loadAgentPath");
        check(ms.contains("provider"), "declares provider");
        check(ms.contains("startLocalManagementAgent"), "declares startLocalManagementAgent");
        check(ms.contains("startManagementAgent"), "declares startManagementAgent");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("hash"), "declares field hash");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("provider"), "declares field provider");
        check(hasCtor(c, "com.sun.tools.attach.spi.AttachProvider", "java.lang.String"), "declares ctor(com.sun.tools.attach.spi.AttachProvider,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
