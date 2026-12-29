/*
 * @test
 * @summary com.sun.tools.classfile.ConstantPool.CONSTANT_MethodHandle_info conformance: hierarchy and declared members via reflection.
 * @run main CONSTANT_MethodHandle_infoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CONSTANT_MethodHandle_infoTest {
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
        Class<?> c = load("com.sun.tools.classfile.ConstantPool$CONSTANT_MethodHandle_info");
        check(c.getName().equals("com.sun.tools.classfile.ConstantPool$CONSTANT_MethodHandle_info"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.classfile.ConstantPool$CPInfo"), "superclass com.sun.tools.classfile.ConstantPool$CPInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("getCPRefInfo"), "declares getCPRefInfo");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("reference_index"), "declares field reference_index");
        check(fs.contains("reference_kind"), "declares field reference_kind");
        check(hasCtor(c, "com.sun.tools.classfile.ConstantPool", "com.sun.tools.classfile.ClassReader"), "declares ctor(com.sun.tools.classfile.ConstantPool,com.sun.tools.classfile.ClassReader)");
        check(hasCtor(c, "com.sun.tools.classfile.ConstantPool", "com.sun.tools.classfile.ConstantPool$RefKind", "int"), "declares ctor(com.sun.tools.classfile.ConstantPool,com.sun.tools.classfile.ConstantPool$RefKind,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
