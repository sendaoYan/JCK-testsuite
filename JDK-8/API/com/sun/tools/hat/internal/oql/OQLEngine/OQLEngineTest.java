/*
 * @test
 * @summary com.sun.tools.hat.internal.oql.OQLEngine conformance: hierarchy and declared members via reflection.
 * @run main OQLEngineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OQLEngineTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.oql.OQLEngine");
        check(c.getName().equals("com.sun.tools.hat.internal.oql.OQLEngine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("call"), "declares call");
        check(ms.contains("debugPrint"), "declares debugPrint");
        check(ms.contains("evalScript"), "declares evalScript");
        check(ms.contains("executeQuery"), "declares executeQuery");
        check(ms.contains("getInitStream"), "declares getInitStream");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isOQLSupported"), "declares isOQLSupported");
        check(ms.contains("toHtml"), "declares toHtml");
        check(ms.contains("wrapJavaObject"), "declares wrapJavaObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("engine"), "declares field engine");
        check(fs.contains("evalMethod"), "declares field evalMethod");
        check(fs.contains("invokeMethod"), "declares field invokeMethod");
        check(fs.contains("oqlSupported"), "declares field oqlSupported");
        check(fs.contains("snapshot"), "declares field snapshot");
        check(hasCtor(c, "com.sun.tools.hat.internal.model.Snapshot"), "declares ctor(com.sun.tools.hat.internal.model.Snapshot)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
