/*
 * @test
 * @summary com.sun.tools.jdi.Packet conformance: hierarchy and declared members via reflection.
 * @run main PacketTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PacketTest {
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
        Class<?> c = load("com.sun.tools.jdi.Packet");
        check(c.getName().equals("com.sun.tools.jdi.Packet"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fromByteArray"), "declares fromByteArray");
        check(ms.contains("toByteArray"), "declares toByteArray");
        check(ms.contains("uniqID"), "declares uniqID");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NoFlags"), "declares field NoFlags");
        check(fs.contains("Reply"), "declares field Reply");
        check(fs.contains("ReplyNoError"), "declares field ReplyNoError");
        check(fs.contains("cmd"), "declares field cmd");
        check(fs.contains("cmdSet"), "declares field cmdSet");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("errorCode"), "declares field errorCode");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("nullData"), "declares field nullData");
        check(fs.contains("replied"), "declares field replied");
        check(fs.contains("uID"), "declares field uID");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
