/*
 * @test
 * @summary sun.jvm.hotspot.code.ScopeValue conformance: hierarchy and declared members via reflection.
 * @run main ScopeValueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScopeValueTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.ScopeValue");
        check(c.getName().equals("sun.jvm.hotspot.code.ScopeValue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isConstantDouble"), "declares isConstantDouble");
        check(ms.contains("isConstantInt"), "declares isConstantInt");
        check(ms.contains("isConstantLong"), "declares isConstantLong");
        check(ms.contains("isConstantOop"), "declares isConstantOop");
        check(ms.contains("isLocation"), "declares isLocation");
        check(ms.contains("isObject"), "declares isObject");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("readFrom"), "declares readFrom");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CONSTANT_DOUBLE_CODE"), "declares field CONSTANT_DOUBLE_CODE");
        check(fs.contains("CONSTANT_INT_CODE"), "declares field CONSTANT_INT_CODE");
        check(fs.contains("CONSTANT_LONG_CODE"), "declares field CONSTANT_LONG_CODE");
        check(fs.contains("CONSTANT_OBJECT_CODE"), "declares field CONSTANT_OBJECT_CODE");
        check(fs.contains("CONSTANT_OBJECT_ID_CODE"), "declares field CONSTANT_OBJECT_ID_CODE");
        check(fs.contains("CONSTANT_OOP_CODE"), "declares field CONSTANT_OOP_CODE");
        check(fs.contains("LOCATION_CODE"), "declares field LOCATION_CODE");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
