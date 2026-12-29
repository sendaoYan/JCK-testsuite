/*
 * @test
 * @summary sun.jvm.hotspot.types.Type conformance: hierarchy and declared members via reflection.
 * @run main TypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.types.Type");
        check(c.getName().equals("sun.jvm.hotspot.types.Type"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAddressField"), "declares getAddressField");
        check(ms.contains("getCIntegerField"), "declares getCIntegerField");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getJBooleanField"), "declares getJBooleanField");
        check(ms.contains("getJByteField"), "declares getJByteField");
        check(ms.contains("getJCharField"), "declares getJCharField");
        check(ms.contains("getJDoubleField"), "declares getJDoubleField");
        check(ms.contains("getJFloatField"), "declares getJFloatField");
        check(ms.contains("getJIntField"), "declares getJIntField");
        check(ms.contains("getJLongField"), "declares getJLongField");
        check(ms.contains("getJShortField"), "declares getJShortField");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNarrowOopField"), "declares getNarrowOopField");
        check(ms.contains("getOopField"), "declares getOopField");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("isCIntegerType"), "declares isCIntegerType");
        check(ms.contains("isCStringType"), "declares isCStringType");
        check(ms.contains("isJavaPrimitiveType"), "declares isJavaPrimitiveType");
        check(ms.contains("isOopType"), "declares isOopType");
        check(ms.contains("isPointerType"), "declares isPointerType");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
