/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaArray conformance: hierarchy and declared members via reflection.
 * @run main JSJavaArrayTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaArrayTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaArray");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaArray"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaObject"), "superclass sun.jvm.hotspot.utilities.soql.JSJavaObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("get"), "declares get");
        check(ms.contains("getArray"), "declares getArray");
        check(ms.contains("getIds"), "declares getIds");
        check(ms.contains("getJSJavaClass"), "declares getJSJavaClass");
        check(ms.contains("has"), "declares has");
        check(ms.contains("isInRange"), "declares isInRange");
        check(ms.contains("put"), "declares put");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Array", "sun.jvm.hotspot.utilities.soql.JSJavaFactory"), "declares ctor(sun.jvm.hotspot.oops.Array,sun.jvm.hotspot.utilities.soql.JSJavaFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
