/*
 * @test
 * @summary com.sun.tools.javac.jvm.ClassFile conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.tools.javac.jvm.ClassFile");
        check(c.getName().equals("com.sun.tools.javac.jvm.ClassFile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("externalize"), "declares externalize");
        check(ms.contains("internalize"), "declares internalize");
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
        check(fs.contains("CONSTANT_NameandType"), "declares field CONSTANT_NameandType");
        check(fs.contains("CONSTANT_String"), "declares field CONSTANT_String");
        check(fs.contains("CONSTANT_Unicode"), "declares field CONSTANT_Unicode");
        check(fs.contains("CONSTANT_Utf8"), "declares field CONSTANT_Utf8");
        check(fs.contains("JAVA_MAGIC"), "declares field JAVA_MAGIC");
        check(fs.contains("MAX_CODE"), "declares field MAX_CODE");
        check(fs.contains("MAX_DIMENSIONS"), "declares field MAX_DIMENSIONS");
        check(fs.contains("MAX_LOCALS"), "declares field MAX_LOCALS");
        check(fs.contains("MAX_PARAMETERS"), "declares field MAX_PARAMETERS");
        check(fs.contains("MAX_STACK"), "declares field MAX_STACK");
        check(fs.contains("REF_getField"), "declares field REF_getField");
        check(fs.contains("REF_getStatic"), "declares field REF_getStatic");
        check(fs.contains("REF_invokeInterface"), "declares field REF_invokeInterface");
        check(fs.contains("REF_invokeSpecial"), "declares field REF_invokeSpecial");
        check(fs.contains("REF_invokeStatic"), "declares field REF_invokeStatic");
        check(fs.contains("REF_invokeVirtual"), "declares field REF_invokeVirtual");
        check(fs.contains("REF_newInvokeSpecial"), "declares field REF_newInvokeSpecial");
        check(fs.contains("REF_putField"), "declares field REF_putField");
        check(fs.contains("REF_putStatic"), "declares field REF_putStatic");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
