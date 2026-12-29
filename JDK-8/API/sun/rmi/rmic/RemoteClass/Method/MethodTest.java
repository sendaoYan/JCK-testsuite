/*
 * @test
 * @summary sun.rmi.rmic.RemoteClass.Method conformance: hierarchy and declared members via reflection.
 * @run main MethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodTest {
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
        Class<?> c = load("sun.rmi.rmic.RemoteClass$Method");
        check(c.getName().equals("sun.rmi.rmic.RemoteClass$Method"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("collectCompatibleExceptions"), "declares collectCompatibleExceptions");
        check(ms.contains("computeMethodHash"), "declares computeMethodHash");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getMemberDefinition"), "declares getMemberDefinition");
        check(ms.contains("getMethodHash"), "declares getMethodHash");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameAndDescriptor"), "declares getNameAndDescriptor");
        check(ms.contains("getOperationString"), "declares getOperationString");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("mergeWith"), "declares mergeWith");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("exceptions"), "declares field exceptions");
        check(fs.contains("memberDef"), "declares field memberDef");
        check(fs.contains("methodHash"), "declares field methodHash");
        check(hasCtor(c, "sun.rmi.rmic.RemoteClass", "sun.tools.java.MemberDefinition"), "declares ctor(sun.rmi.rmic.RemoteClass,sun.tools.java.MemberDefinition)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
