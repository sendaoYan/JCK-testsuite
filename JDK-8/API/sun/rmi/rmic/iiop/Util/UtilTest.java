/*
 * @test
 * @summary sun.rmi.rmic.iiop.Util conformance: hierarchy and declared members via reflection.
 * @run main UtilTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UtilTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.Util");
        check(c.getName().equals("sun.rmi.rmic.iiop.Util"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Constants"), "implements sun.rmi.rmic.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("correctPackageName"), "declares correctPackageName");
        check(ms.contains("ensureDirectory"), "declares ensureDirectory");
        check(ms.contains("getOutputDirectoryFor"), "declares getOutputDirectoryFor");
        check(ms.contains("getOutputDirectoryForIDL"), "declares getOutputDirectoryForIDL");
        check(ms.contains("getOutputDirectoryForStub"), "declares getOutputDirectoryForStub");
        check(ms.contains("hasOffendingPrefix"), "declares hasOffendingPrefix");
        check(ms.contains("isOffendingPackage"), "declares isOffendingPackage");
        check(ms.contains("packagePrefix"), "declares packagePrefix");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
