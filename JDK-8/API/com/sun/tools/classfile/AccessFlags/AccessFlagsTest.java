/*
 * @test
 * @summary com.sun.tools.classfile.AccessFlags conformance: hierarchy and declared members via reflection.
 * @run main AccessFlagsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AccessFlagsTest {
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
        Class<?> c = load("com.sun.tools.classfile.AccessFlags");
        check(c.getName().equals("com.sun.tools.classfile.AccessFlags"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("flagToModifier"), "declares flagToModifier");
        check(ms.contains("flagToName"), "declares flagToName");
        check(ms.contains("getClassFlags"), "declares getClassFlags");
        check(ms.contains("getClassModifiers"), "declares getClassModifiers");
        check(ms.contains("getFieldFlags"), "declares getFieldFlags");
        check(ms.contains("getFieldModifiers"), "declares getFieldModifiers");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getInnerClassFlags"), "declares getInnerClassFlags");
        check(ms.contains("getInnerClassModifiers"), "declares getInnerClassModifiers");
        check(ms.contains("getMethodFlags"), "declares getMethodFlags");
        check(ms.contains("getMethodModifiers"), "declares getMethodModifiers");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("ignore"), "declares ignore");
        check(ms.contains("is"), "declares is");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACC_ABSTRACT"), "declares field ACC_ABSTRACT");
        check(fs.contains("ACC_ANNOTATION"), "declares field ACC_ANNOTATION");
        check(fs.contains("ACC_BRIDGE"), "declares field ACC_BRIDGE");
        check(fs.contains("ACC_ENUM"), "declares field ACC_ENUM");
        check(fs.contains("ACC_FINAL"), "declares field ACC_FINAL");
        check(fs.contains("ACC_INTERFACE"), "declares field ACC_INTERFACE");
        check(fs.contains("ACC_MANDATED"), "declares field ACC_MANDATED");
        check(fs.contains("ACC_NATIVE"), "declares field ACC_NATIVE");
        check(fs.contains("ACC_PRIVATE"), "declares field ACC_PRIVATE");
        check(fs.contains("ACC_PROTECTED"), "declares field ACC_PROTECTED");
        check(fs.contains("ACC_PUBLIC"), "declares field ACC_PUBLIC");
        check(fs.contains("ACC_STATIC"), "declares field ACC_STATIC");
        check(fs.contains("ACC_STRICT"), "declares field ACC_STRICT");
        check(fs.contains("ACC_SUPER"), "declares field ACC_SUPER");
        check(fs.contains("ACC_SYNCHRONIZED"), "declares field ACC_SYNCHRONIZED");
        check(fs.contains("ACC_SYNTHETIC"), "declares field ACC_SYNTHETIC");
        check(fs.contains("ACC_TRANSIENT"), "declares field ACC_TRANSIENT");
        check(fs.contains("ACC_VARARGS"), "declares field ACC_VARARGS");
        check(fs.contains("ACC_VOLATILE"), "declares field ACC_VOLATILE");
        check(fs.contains("classFlags"), "declares field classFlags");
        check(fs.contains("classModifiers"), "declares field classModifiers");
        check(fs.contains("fieldFlags"), "declares field fieldFlags");
        check(fs.contains("fieldModifiers"), "declares field fieldModifiers");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("innerClassFlags"), "declares field innerClassFlags");
        check(fs.contains("innerClassModifiers"), "declares field innerClassModifiers");
        check(fs.contains("methodFlags"), "declares field methodFlags");
        check(fs.contains("methodModifiers"), "declares field methodModifiers");
        check(hasCtor(c, "com.sun.tools.classfile.ClassReader"), "declares ctor(com.sun.tools.classfile.ClassReader)");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
