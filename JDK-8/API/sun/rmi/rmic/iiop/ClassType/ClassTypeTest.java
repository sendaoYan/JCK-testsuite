/*
 * @test
 * @summary sun.rmi.rmic.iiop.ClassType conformance: hierarchy and declared members via reflection.
 * @run main ClassTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTypeTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.ClassType");
        check(c.getName().equals("sun.rmi.rmic.iiop.ClassType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.CompoundType"), "superclass sun.rmi.rmic.iiop.CompoundType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExceptionDescription"), "declares addExceptionDescription");
        check(ms.contains("destroy"), "declares destroy");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("initParents"), "declares initParents");
        check(ms.contains("print"), "declares print");
        check(ms.contains("swapInvalidTypes"), "declares swapInvalidTypes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("parent"), "declares field parent");
        check(hasCtor(c, "int", "sun.tools.java.ClassDefinition", "sun.rmi.rmic.iiop.ContextStack"), "declares ctor(int,sun.tools.java.ClassDefinition,sun.rmi.rmic.iiop.ContextStack)");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "int", "sun.tools.java.ClassDefinition"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,int,sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "sun.tools.java.ClassDefinition", "int"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,sun.tools.java.ClassDefinition,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
