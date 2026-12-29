/*
 * @test
 * @summary sun.jvm.hotspot.oops.InstanceKlass.InnerClassAttributeOffset conformance: hierarchy and declared members via reflection.
 * @run main InnerClassAttributeOffsetTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InnerClassAttributeOffsetTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.InstanceKlass$InnerClassAttributeOffset");
        check(c.getName().equals("sun.jvm.hotspot.oops.InstanceKlass$InnerClassAttributeOffset"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("innerClassAccessFlagsOffset"), "declares field innerClassAccessFlagsOffset");
        check(fs.contains("innerClassInnerClassInfoOffset"), "declares field innerClassInnerClassInfoOffset");
        check(fs.contains("innerClassInnerNameOffset"), "declares field innerClassInnerNameOffset");
        check(fs.contains("innerClassNextOffset"), "declares field innerClassNextOffset");
        check(fs.contains("innerClassOuterClassInfoOffset"), "declares field innerClassOuterClassInfoOffset");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
