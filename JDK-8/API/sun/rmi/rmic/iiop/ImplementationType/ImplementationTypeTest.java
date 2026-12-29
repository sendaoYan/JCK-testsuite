/*
 * @test
 * @summary sun.rmi.rmic.iiop.ImplementationType conformance: hierarchy and declared members via reflection.
 * @run main ImplementationTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ImplementationTypeTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.ImplementationType");
        check(c.getName().equals("sun.rmi.rmic.iiop.ImplementationType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.ClassType"), "superclass sun.rmi.rmic.iiop.ClassType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkMethods"), "declares checkMethods");
        check(ms.contains("copyRemoteMethods"), "declares copyRemoteMethods");
        check(ms.contains("couldBeImplementation"), "declares couldBeImplementation");
        check(ms.contains("forImplementation"), "declares forImplementation");
        check(ms.contains("getTypeDescription"), "declares getTypeDescription");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("updateExceptions"), "declares updateExceptions");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "sun.tools.java.ClassDefinition"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,sun.tools.java.ClassDefinition)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
