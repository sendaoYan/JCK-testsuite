/*
 * @test
 * @summary sun.jvm.hotspot.oops.FieldType conformance: hierarchy and declared members via reflection.
 * @run main FieldTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FieldTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.FieldType");
        check(c.getName().equals("sun.jvm.hotspot.oops.FieldType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArrayInfo"), "declares getArrayInfo");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isBoolean"), "declares isBoolean");
        check(ms.contains("isByte"), "declares isByte");
        check(ms.contains("isChar"), "declares isChar");
        check(ms.contains("isDouble"), "declares isDouble");
        check(ms.contains("isFloat"), "declares isFloat");
        check(ms.contains("isInt"), "declares isInt");
        check(ms.contains("isLong"), "declares isLong");
        check(ms.contains("isObject"), "declares isObject");
        check(ms.contains("isOop"), "declares isOop");
        check(ms.contains("isShort"), "declares isShort");
        check(ms.contains("skipOptionalSize"), "declares skipOptionalSize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("first"), "declares field first");
        check(fs.contains("signature"), "declares field signature");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Symbol"), "declares ctor(sun.jvm.hotspot.oops.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
