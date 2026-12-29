/*
 * @test
 * @summary jdk.nashorn.internal.runtime.FunctionInitializer conformance: hierarchy and declared members via reflection.
 * @run main FunctionInitializerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FunctionInitializerTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.FunctionInitializer");
        check(c.getName().equals("jdk.nashorn.internal.runtime.FunctionInitializer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getCode"), "declares getCode");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getInvalidatedProgramPoints"), "declares getInvalidatedProgramPoints");
        check(ms.contains("getMethodType"), "declares getMethodType");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("setCode"), "declares setCode");
        check(ms.contains("writeObject"), "declares writeObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("className"), "declares field className");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("invalidatedProgramPoints"), "declares field invalidatedProgramPoints");
        check(fs.contains("methodType"), "declares field methodType");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "jdk.nashorn.internal.ir.FunctionNode"), "declares ctor(jdk.nashorn.internal.ir.FunctionNode)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.FunctionNode", "java.util.Map"), "declares ctor(jdk.nashorn.internal.ir.FunctionNode,java.util.Map)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
