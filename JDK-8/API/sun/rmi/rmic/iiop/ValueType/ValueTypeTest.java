/*
 * @test
 * @summary sun.rmi.rmic.iiop.ValueType conformance: hierarchy and declared members via reflection.
 * @run main ValueTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ValueTypeTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.ValueType");
        check(c.getName().equals("sun.rmi.rmic.iiop.ValueType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.ClassType"), "superclass sun.rmi.rmic.iiop.ClassType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkPersistentFields"), "declares checkPersistentFields");
        check(ms.contains("couldBeValue"), "declares couldBeValue");
        check(ms.contains("forValue"), "declares forValue");
        check(ms.contains("getPersistentFields"), "declares getPersistentFields");
        check(ms.contains("getTypeDescription"), "declares getTypeDescription");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isCustom"), "declares isCustom");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("isCustom"), "declares field isCustom");
        check(hasCtor(c, "sun.tools.java.ClassDefinition", "sun.rmi.rmic.iiop.ContextStack", "boolean"), "declares ctor(sun.tools.java.ClassDefinition,sun.rmi.rmic.iiop.ContextStack,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
