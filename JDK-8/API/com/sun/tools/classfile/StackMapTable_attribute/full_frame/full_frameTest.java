/*
 * @test
 * @summary com.sun.tools.classfile.StackMapTable_attribute.full_frame conformance: hierarchy and declared members via reflection.
 * @run main full_frameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class full_frameTest {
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
        Class<?> c = load("com.sun.tools.classfile.StackMapTable_attribute$full_frame");
        check(c.getName().equals("com.sun.tools.classfile.StackMapTable_attribute$full_frame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.classfile.StackMapTable_attribute$stack_map_frame"), "superclass com.sun.tools.classfile.StackMapTable_attribute$stack_map_frame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getOffsetDelta"), "declares getOffsetDelta");
        check(ms.contains("length"), "declares length");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("locals"), "declares field locals");
        check(fs.contains("number_of_locals"), "declares field number_of_locals");
        check(fs.contains("number_of_stack_items"), "declares field number_of_stack_items");
        check(fs.contains("offset_delta"), "declares field offset_delta");
        check(fs.contains("stack"), "declares field stack");
        check(hasCtor(c, "int", "com.sun.tools.classfile.ClassReader"), "declares ctor(int,com.sun.tools.classfile.ClassReader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
