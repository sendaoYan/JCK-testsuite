/*
 * @test
 * @summary sun.tools.java.BinaryConstantPool conformance: hierarchy and declared members via reflection.
 * @run main BinaryConstantPoolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BinaryConstantPoolTest {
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
        Class<?> c = load("sun.tools.java.BinaryConstantPool");
        check(c.getName().equals("sun.tools.java.BinaryConstantPool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createIndexHash"), "declares createIndexHash");
        check(ms.contains("getConstant"), "declares getConstant");
        check(ms.contains("getConstantType"), "declares getConstantType");
        check(ms.contains("getDeclaration"), "declares getDeclaration");
        check(ms.contains("getDeclarationFromName"), "declares getDeclarationFromName");
        check(ms.contains("getDependencies"), "declares getDependencies");
        check(ms.contains("getIdentifier"), "declares getIdentifier");
        check(ms.contains("getInteger"), "declares getInteger");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("indexObject"), "declares indexObject");
        check(ms.contains("indexString"), "declares indexString");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MoreStuff"), "declares field MoreStuff");
        check(fs.contains("cpool"), "declares field cpool");
        check(fs.contains("indexHashAscii"), "declares field indexHashAscii");
        check(fs.contains("indexHashObject"), "declares field indexHashObject");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "java.io.DataInputStream"), "declares ctor(java.io.DataInputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
