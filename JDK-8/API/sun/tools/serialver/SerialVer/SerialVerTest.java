/*
 * @test
 * @summary sun.tools.serialver.SerialVer conformance: hierarchy and declared members via reflection.
 * @run main SerialVerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SerialVerTest {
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
        Class<?> c = load("sun.tools.serialver.SerialVer");
        check(c.getName().equals("sun.tools.serialver.SerialVer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.applet.Applet"), "superclass java.applet.Applet");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("action"), "declares action");
        check(ms.contains("handleEvent"), "declares handleEvent");
        check(ms.contains("init"), "declares init");
        check(ms.contains("initializeLoader"), "declares initializeLoader");
        check(ms.contains("main"), "declares main");
        check(ms.contains("resolveClass"), "declares resolveClass");
        check(ms.contains("serialSyntax"), "declares serialSyntax");
        check(ms.contains("show"), "declares show");
        check(ms.contains("showWindow"), "declares showWindow");
        check(ms.contains("start"), "declares start");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classname_t"), "declares field classname_t");
        check(fs.contains("footer_l"), "declares field footer_l");
        check(fs.contains("gb"), "declares field gb");
        check(fs.contains("loader"), "declares field loader");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("serialversion_t"), "declares field serialversion_t");
        check(fs.contains("show_b"), "declares field show_b");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
