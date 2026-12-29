/*
 * @test
 * @summary com.sun.source.util.Trees conformance: hierarchy and declared members via reflection.
 * @run main TreesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TreesTest {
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
        Class<?> c = load("com.sun.source.util.Trees");
        check(c.getName().equals("com.sun.source.util.Trees"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDocComment"), "declares getDocComment");
        check(ms.contains("getElement"), "declares getElement");
        check(ms.contains("getJavacTrees"), "declares getJavacTrees");
        check(ms.contains("getLub"), "declares getLub");
        check(ms.contains("getOriginalType"), "declares getOriginalType");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSourcePositions"), "declares getSourcePositions");
        check(ms.contains("getTree"), "declares getTree");
        check(ms.contains("getTypeMirror"), "declares getTypeMirror");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAccessible"), "declares isAccessible");
        check(ms.contains("printMessage"), "declares printMessage");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
