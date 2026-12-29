/*
 * @test
 * @summary sun.jvm.hotspot.code.ObjectValue conformance: hierarchy and declared members via reflection.
 * @run main ObjectValueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectValueTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.ObjectValue");
        check(c.getName().equals("sun.jvm.hotspot.code.ObjectValue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.code.ScopeValue"), "superclass sun.jvm.hotspot.code.ScopeValue");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fieldsSize"), "declares fieldsSize");
        check(ms.contains("getFieldAt"), "declares getFieldAt");
        check(ms.contains("getFieldsValue"), "declares getFieldsValue");
        check(ms.contains("getKlass"), "declares getKlass");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("id"), "declares id");
        check(ms.contains("isObject"), "declares isObject");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printFieldsOn"), "declares printFieldsOn");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("readObject"), "declares readObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("fieldsValue"), "declares field fieldsValue");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("klass"), "declares field klass");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
