/*
 * @test
 * @summary com.sun.tools.classfile.ConstantPool.CPRefInfo conformance: hierarchy and declared members via reflection.
 * @run main CPRefInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CPRefInfoTest {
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
        Class<?> c = load("com.sun.tools.classfile.ConstantPool$CPRefInfo");
        check(c.getName().equals("com.sun.tools.classfile.ConstantPool$CPRefInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.classfile.ConstantPool$CPInfo"), "superclass com.sun.tools.classfile.ConstantPool$CPInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("getClassInfo"), "declares getClassInfo");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getNameAndTypeInfo"), "declares getNameAndTypeInfo");
        check(ms.contains("getTag"), "declares getTag");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("class_index"), "declares field class_index");
        check(fs.contains("name_and_type_index"), "declares field name_and_type_index");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "com.sun.tools.classfile.ConstantPool", "com.sun.tools.classfile.ClassReader", "int"), "declares ctor(com.sun.tools.classfile.ConstantPool,com.sun.tools.classfile.ClassReader,int)");
        check(hasCtor(c, "com.sun.tools.classfile.ConstantPool", "int", "int", "int"), "declares ctor(com.sun.tools.classfile.ConstantPool,int,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
