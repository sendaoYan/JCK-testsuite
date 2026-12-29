/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.SOQLEngine conformance: hierarchy and declared members via reflection.
 * @run main SOQLEngineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SOQLEngineTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.SOQLEngine");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.SOQLEngine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaScriptEngine"), "superclass sun.jvm.hotspot.utilities.soql.JSJavaScriptEngine");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("beginQuery"), "declares beginQuery");
        check(ms.contains("debugPrint"), "declares debugPrint");
        check(ms.contains("dispatchObject"), "declares dispatchObject");
        check(ms.contains("endQuery"), "declares endQuery");
        check(ms.contains("executeQuery"), "declares executeQuery");
        check(ms.contains("getEngine"), "declares getEngine");
        check(ms.contains("getJSJavaFactory"), "declares getJSJavaFactory");
        check(ms.contains("getObjectReader"), "declares getObjectReader");
        check(ms.contains("isQuitting"), "declares isQuitting");
        check(ms.contains("iterateOops"), "declares iterateOops");
        check(ms.contains("quit"), "declares quit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("objReader"), "declares field objReader");
        check(fs.contains("soleInstance"), "declares field soleInstance");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
