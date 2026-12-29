/*
 * @test
 * @summary com.sun.tools.classfile.ClassReader conformance: hierarchy and declared members via reflection.
 * @run main ClassReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassReaderTest {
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
        Class<?> c = load("com.sun.tools.classfile.ClassReader");
        check(c.getName().equals("com.sun.tools.classfile.ClassReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getClassFile"), "declares getClassFile");
        check(ms.contains("getConstantPool"), "declares getConstantPool");
        check(ms.contains("readAttribute"), "declares readAttribute");
        check(ms.contains("readDouble"), "declares readDouble");
        check(ms.contains("readFloat"), "declares readFloat");
        check(ms.contains("readFully"), "declares readFully");
        check(ms.contains("readInt"), "declares readInt");
        check(ms.contains("readLong"), "declares readLong");
        check(ms.contains("readUTF"), "declares readUTF");
        check(ms.contains("readUnsignedByte"), "declares readUnsignedByte");
        check(ms.contains("readUnsignedShort"), "declares readUnsignedShort");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attributeFactory"), "declares field attributeFactory");
        check(fs.contains("classFile"), "declares field classFile");
        check(fs.contains("in"), "declares field in");
        check(hasCtor(c, "com.sun.tools.classfile.ClassFile", "java.io.InputStream", "com.sun.tools.classfile.Attribute$Factory"), "declares ctor(com.sun.tools.classfile.ClassFile,java.io.InputStream,com.sun.tools.classfile.Attribute$Factory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
