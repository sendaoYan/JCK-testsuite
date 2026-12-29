/*
 * @test
 * @summary sun.jvm.hotspot.tools.jcore.ByteCodeRewriter conformance: hierarchy and declared members via reflection.
 * @run main ByteCodeRewriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ByteCodeRewriterTest {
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
        Class<?> c = load("sun.jvm.hotspot.tools.jcore.ByteCodeRewriter");
        check(c.getName().equals("sun.jvm.hotspot.tools.jcore.ByteCodeRewriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debugMessage"), "declares debugMessage");
        check(ms.contains("getConstantPoolIndex"), "declares getConstantPoolIndex");
        check(ms.contains("getConstantPoolIndexFromRefMap"), "declares getConstantPoolIndexFromRefMap");
        check(ms.contains("rewrite"), "declares rewrite");
        check(ms.contains("writeShort"), "declares writeShort");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("bytes"), "declares field bytes");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("cpCache"), "declares field cpCache");
        check(fs.contains("cpool"), "declares field cpool");
        check(fs.contains("jintSize"), "declares field jintSize");
        check(fs.contains("method"), "declares field method");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method", "sun.jvm.hotspot.oops.ConstantPool", "[B"), "declares ctor(sun.jvm.hotspot.oops.Method,sun.jvm.hotspot.oops.ConstantPool,[B)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
