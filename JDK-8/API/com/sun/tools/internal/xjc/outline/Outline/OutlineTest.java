/*
 * @test
 * @summary com.sun.tools.internal.xjc.outline.Outline conformance: hierarchy and declared members via reflection.
 * @run main OutlineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OutlineTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.outline.Outline");
        check(c.getName().equals("com.sun.tools.internal.xjc.outline.Outline"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addRuntime"), "declares addRuntime");
        check(ms.contains("getAllPackageContexts"), "declares getAllPackageContexts");
        check(ms.contains("getClassFactory"), "declares getClassFactory");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getClazz"), "declares getClazz");
        check(ms.contains("getCodeModel"), "declares getCodeModel");
        check(ms.contains("getContainer"), "declares getContainer");
        check(ms.contains("getElement"), "declares getElement");
        check(ms.contains("getEnum"), "declares getEnum");
        check(ms.contains("getEnums"), "declares getEnums");
        check(ms.contains("getErrorReceiver"), "declares getErrorReceiver");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getModel"), "declares getModel");
        check(ms.contains("getPackageContext"), "declares getPackageContext");
        check(ms.contains("resolve"), "declares resolve");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
