/*
 * @test
 * @summary jdk.nashorn.internal.runtime.StoredScript conformance: hierarchy and declared members via reflection.
 * @run main StoredScriptTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StoredScriptTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.StoredScript");
        check(c.getName().equals("jdk.nashorn.internal.runtime.StoredScript"), "binary name");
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
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getCompilationId"), "declares getCompilationId");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("installClasses"), "declares installClasses");
        check(ms.contains("installFunction"), "declares installFunction");
        check(ms.contains("installScript"), "declares installScript");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classBytes"), "declares field classBytes");
        check(fs.contains("compilationId"), "declares field compilationId");
        check(fs.contains("constants"), "declares field constants");
        check(fs.contains("initializers"), "declares field initializers");
        check(fs.contains("mainClassName"), "declares field mainClassName");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "java.lang.String", "java.util.Map", "java.util.Map", "[Ljava.lang.Object;"), "declares ctor(int,java.lang.String,java.util.Map,java.util.Map,[Ljava.lang.Object;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
