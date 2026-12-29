/*
 * @test
 * @summary com.sun.tools.hat.internal.model.JavaLazyReadObject conformance: hierarchy and declared members via reflection.
 * @run main JavaLazyReadObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaLazyReadObjectTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.JavaLazyReadObject");
        check(c.getName().equals("com.sun.tools.hat.internal.model.JavaLazyReadObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.hat.internal.model.JavaHeapObject"), "superclass com.sun.tools.hat.internal.model.JavaHeapObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("booleanAt"), "declares booleanAt");
        check(ms.contains("byteAt"), "declares byteAt");
        check(ms.contains("charAt"), "declares charAt");
        check(ms.contains("doubleAt"), "declares doubleAt");
        check(ms.contains("floatAt"), "declares floatAt");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getIdValue"), "declares getIdValue");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValueLength"), "declares getValueLength");
        check(ms.contains("intAt"), "declares intAt");
        check(ms.contains("longAt"), "declares longAt");
        check(ms.contains("makeId"), "declares makeId");
        check(ms.contains("objectIdAt"), "declares objectIdAt");
        check(ms.contains("readValue"), "declares readValue");
        check(ms.contains("readValueLength"), "declares readValueLength");
        check(ms.contains("shortAt"), "declares shortAt");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("offset"), "declares field offset");
        check(hasCtor(c, "long"), "declares ctor(long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
