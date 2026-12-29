/*
 * @test
 * @summary sun.jvm.hotspot.oops.TypeArrayKlass conformance: hierarchy and declared members via reflection.
 * @run main TypeArrayKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeArrayKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.TypeArrayKlass");
        check(c.getName().equals("sun.jvm.hotspot.oops.TypeArrayKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.ArrayKlass"), "superclass sun.jvm.hotspot.oops.ArrayKlass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arrayKlassImpl"), "declares arrayKlassImpl");
        check(ms.contains("getElementTypeName"), "declares getElementTypeName");
        check(ms.contains("getMaxLength"), "declares getMaxLength");
        check(ms.contains("getTypeName"), "declares getTypeName");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("printValueOn"), "declares printValueOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("T_BOOLEAN"), "declares field T_BOOLEAN");
        check(fs.contains("T_BYTE"), "declares field T_BYTE");
        check(fs.contains("T_CHAR"), "declares field T_CHAR");
        check(fs.contains("T_DOUBLE"), "declares field T_DOUBLE");
        check(fs.contains("T_FLOAT"), "declares field T_FLOAT");
        check(fs.contains("T_INT"), "declares field T_INT");
        check(fs.contains("T_LONG"), "declares field T_LONG");
        check(fs.contains("T_SHORT"), "declares field T_SHORT");
        check(fs.contains("maxLength"), "declares field maxLength");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
