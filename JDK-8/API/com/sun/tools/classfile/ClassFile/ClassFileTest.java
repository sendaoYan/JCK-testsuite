/*
 * @test
 * @summary com.sun.tools.classfile.ClassFile conformance: hierarchy and declared members via reflection.
 * @run main ClassFileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassFileTest {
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
        Class<?> c = load("com.sun.tools.classfile.ClassFile");
        check(c.getName().equals("com.sun.tools.classfile.ClassFile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("getAttribute"), "declares getAttribute");
        check(ms.contains("getInterfaceName"), "declares getInterfaceName");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSuperclassName"), "declares getSuperclassName");
        check(ms.contains("isClass"), "declares isClass");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("read"), "declares read");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("access_flags"), "declares field access_flags");
        check(fs.contains("attributes"), "declares field attributes");
        check(fs.contains("constant_pool"), "declares field constant_pool");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("magic"), "declares field magic");
        check(fs.contains("major_version"), "declares field major_version");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("minor_version"), "declares field minor_version");
        check(fs.contains("super_class"), "declares field super_class");
        check(fs.contains("this_class"), "declares field this_class");
        check(hasCtor(c, "int", "int", "int", "com.sun.tools.classfile.ConstantPool", "com.sun.tools.classfile.AccessFlags", "int", "int", "[I", "[Lcom.sun.tools.classfile.Field;", "[Lcom.sun.tools.classfile.Method;", "com.sun.tools.classfile.Attributes"), "declares ctor(int,int,int,com.sun.tools.classfile.ConstantPool,com.sun.tools.classfile.AccessFlags,int,int,[I,[Lcom.sun.tools.classfile.Field;,[Lcom.sun.tools.classfile.Method;,com.sun.tools.classfile.Attributes)");
        check(hasCtor(c, "java.io.InputStream", "com.sun.tools.classfile.Attribute$Factory"), "declares ctor(java.io.InputStream,com.sun.tools.classfile.Attribute$Factory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
