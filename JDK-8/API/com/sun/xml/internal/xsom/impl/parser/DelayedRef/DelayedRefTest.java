/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.DelayedRef conformance: hierarchy and declared members via reflection.
 * @run main DelayedRefTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DelayedRefTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.DelayedRef");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.DelayedRef"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.parser.Patch"), "implements com.sun.xml.internal.xsom.impl.parser.Patch");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_get"), "declares _get");
        check(ms.contains("getErrorProperty"), "declares getErrorProperty");
        check(ms.contains("redefine"), "declares redefine");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolveReference"), "declares resolveReference");
        check(ms.contains("run"), "declares run");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("manager"), "declares field manager");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("schema"), "declares field schema");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.PatcherManager", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.SchemaImpl", "com.sun.xml.internal.xsom.impl.UName"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.PatcherManager,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.SchemaImpl,com.sun.xml.internal.xsom.impl.UName)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
