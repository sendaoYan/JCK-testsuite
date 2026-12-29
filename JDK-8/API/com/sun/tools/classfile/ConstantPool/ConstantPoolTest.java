/*
 * @test
 * @summary com.sun.tools.classfile.ConstantPool conformance: hierarchy and declared members via reflection.
 * @run main ConstantPoolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantPoolTest {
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
        Class<?> c = load("com.sun.tools.classfile.ConstantPool");
        check(c.getName().equals("com.sun.tools.classfile.ConstantPool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("entries"), "declares entries");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getClassInfo"), "declares getClassInfo");
        check(ms.contains("getNameAndTypeInfo"), "declares getNameAndTypeInfo");
        check(ms.contains("getUTF8Index"), "declares getUTF8Index");
        check(ms.contains("getUTF8Info"), "declares getUTF8Info");
        check(ms.contains("getUTF8Value"), "declares getUTF8Value");
        check(ms.contains("size"), "declares size");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CONSTANT_Class"), "declares field CONSTANT_Class");
        check(fs.contains("CONSTANT_Double"), "declares field CONSTANT_Double");
        check(fs.contains("CONSTANT_Fieldref"), "declares field CONSTANT_Fieldref");
        check(fs.contains("CONSTANT_Float"), "declares field CONSTANT_Float");
        check(fs.contains("CONSTANT_Integer"), "declares field CONSTANT_Integer");
        check(fs.contains("CONSTANT_InterfaceMethodref"), "declares field CONSTANT_InterfaceMethodref");
        check(fs.contains("CONSTANT_InvokeDynamic"), "declares field CONSTANT_InvokeDynamic");
        check(fs.contains("CONSTANT_Long"), "declares field CONSTANT_Long");
        check(fs.contains("CONSTANT_MethodHandle"), "declares field CONSTANT_MethodHandle");
        check(fs.contains("CONSTANT_MethodType"), "declares field CONSTANT_MethodType");
        check(fs.contains("CONSTANT_Methodref"), "declares field CONSTANT_Methodref");
        check(fs.contains("CONSTANT_NameAndType"), "declares field CONSTANT_NameAndType");
        check(fs.contains("CONSTANT_String"), "declares field CONSTANT_String");
        check(fs.contains("CONSTANT_Utf8"), "declares field CONSTANT_Utf8");
        check(fs.contains("pool"), "declares field pool");
        check(hasCtor(c, "[Lcom.sun.tools.classfile.ConstantPool$CPInfo;"), "declares ctor([Lcom.sun.tools.classfile.ConstantPool$CPInfo;)");
        check(hasCtor(c, "com.sun.tools.classfile.ClassReader"), "declares ctor(com.sun.tools.classfile.ClassReader)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
