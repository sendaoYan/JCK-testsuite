/*
 * @test
 * @summary com.sun.tools.classfile.ConstantPool.RefKind conformance: hierarchy and declared members via reflection.
 * @run main RefKindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RefKindTest {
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
        Class<?> c = load("com.sun.tools.classfile.ConstantPool$RefKind");
        check(c.getName().equals("com.sun.tools.classfile.ConstantPool$RefKind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getRefkind"), "declares getRefkind");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("REF_getField"), "declares field REF_getField");
        check(fs.contains("REF_getStatic"), "declares field REF_getStatic");
        check(fs.contains("REF_invokeInterface"), "declares field REF_invokeInterface");
        check(fs.contains("REF_invokeSpecial"), "declares field REF_invokeSpecial");
        check(fs.contains("REF_invokeStatic"), "declares field REF_invokeStatic");
        check(fs.contains("REF_invokeVirtual"), "declares field REF_invokeVirtual");
        check(fs.contains("REF_newInvokeSpecial"), "declares field REF_newInvokeSpecial");
        check(fs.contains("REF_putField"), "declares field REF_putField");
        check(fs.contains("REF_putStatic"), "declares field REF_putStatic");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "java.lang.String", "int", "int", "java.lang.String"), "declares ctor(java.lang.String,int,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
