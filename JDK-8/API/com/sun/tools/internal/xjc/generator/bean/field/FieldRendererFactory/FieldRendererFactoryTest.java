/*
 * @test
 * @summary com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory conformance: hierarchy and declared members via reflection.
 * @run main FieldRendererFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FieldRendererFactoryTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory");
        check(c.getName().equals("com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArray"), "declares getArray");
        check(ms.contains("getConst"), "declares getConst");
        check(ms.contains("getContentList"), "declares getContentList");
        check(ms.contains("getDefault"), "declares getDefault");
        check(ms.contains("getDummyList"), "declares getDummyList");
        check(ms.contains("getList"), "declares getList");
        check(ms.contains("getRequiredUnboxed"), "declares getRequiredUnboxed");
        check(ms.contains("getSingle"), "declares getSingle");
        check(ms.contains("getSinglePrimitiveAccess"), "declares getSinglePrimitiveAccess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARRAY"), "declares field ARRAY");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("REQUIRED_UNBOXED"), "declares field REQUIRED_UNBOXED");
        check(fs.contains("SINGLE"), "declares field SINGLE");
        check(fs.contains("SINGLE_PRIMITIVE_ACCESS"), "declares field SINGLE_PRIMITIVE_ACCESS");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
