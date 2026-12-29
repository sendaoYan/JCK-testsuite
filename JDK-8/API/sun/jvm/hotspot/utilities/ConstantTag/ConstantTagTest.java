/*
 * @test
 * @summary sun.jvm.hotspot.utilities.ConstantTag conformance: hierarchy and declared members via reflection.
 * @run main ConstantTagTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantTagTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.ConstantTag");
        check(c.getName().equals("sun.jvm.hotspot.utilities.ConstantTag"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("basicType"), "declares basicType");
        check(ms.contains("isDouble"), "declares isDouble");
        check(ms.contains("isField"), "declares isField");
        check(ms.contains("isFieldOrMethod"), "declares isFieldOrMethod");
        check(ms.contains("isFloat"), "declares isFloat");
        check(ms.contains("isInt"), "declares isInt");
        check(ms.contains("isInterfaceMethod"), "declares isInterfaceMethod");
        check(ms.contains("isInvalid"), "declares isInvalid");
        check(ms.contains("isInvokeDynamic"), "declares isInvokeDynamic");
        check(ms.contains("isKlass"), "declares isKlass");
        check(ms.contains("isKlassIndex"), "declares isKlassIndex");
        check(ms.contains("isKlassReference"), "declares isKlassReference");
        check(ms.contains("isLong"), "declares isLong");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("isMethodHandle"), "declares isMethodHandle");
        check(ms.contains("isMethodType"), "declares isMethodType");
        check(ms.contains("isNameAndType"), "declares isNameAndType");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("isStringIndex"), "declares isStringIndex");
        check(ms.contains("isSymbol"), "declares isSymbol");
        check(ms.contains("isUnresolveKlassInError"), "declares isUnresolveKlassInError");
        check(ms.contains("isUnresolvedKlass"), "declares isUnresolvedKlass");
        check(ms.contains("isUtf8"), "declares isUtf8");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("value"), "declares value");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JVM_CONSTANT_Class"), "declares field JVM_CONSTANT_Class");
        check(fs.contains("JVM_CONSTANT_ClassIndex"), "declares field JVM_CONSTANT_ClassIndex");
        check(fs.contains("JVM_CONSTANT_Double"), "declares field JVM_CONSTANT_Double");
        check(fs.contains("JVM_CONSTANT_Fieldref"), "declares field JVM_CONSTANT_Fieldref");
        check(fs.contains("JVM_CONSTANT_Float"), "declares field JVM_CONSTANT_Float");
        check(fs.contains("JVM_CONSTANT_Integer"), "declares field JVM_CONSTANT_Integer");
        check(fs.contains("JVM_CONSTANT_InterfaceMethodref"), "declares field JVM_CONSTANT_InterfaceMethodref");
        check(fs.contains("JVM_CONSTANT_Invalid"), "declares field JVM_CONSTANT_Invalid");
        check(fs.contains("JVM_CONSTANT_InvokeDynamic"), "declares field JVM_CONSTANT_InvokeDynamic");
        check(fs.contains("JVM_CONSTANT_Long"), "declares field JVM_CONSTANT_Long");
        check(fs.contains("JVM_CONSTANT_MethodHandle"), "declares field JVM_CONSTANT_MethodHandle");
        check(fs.contains("JVM_CONSTANT_MethodHandleInError"), "declares field JVM_CONSTANT_MethodHandleInError");
        check(fs.contains("JVM_CONSTANT_MethodType"), "declares field JVM_CONSTANT_MethodType");
        check(fs.contains("JVM_CONSTANT_MethodTypeInError"), "declares field JVM_CONSTANT_MethodTypeInError");
        check(fs.contains("JVM_CONSTANT_Methodref"), "declares field JVM_CONSTANT_Methodref");
        check(fs.contains("JVM_CONSTANT_NameAndType"), "declares field JVM_CONSTANT_NameAndType");
        check(fs.contains("JVM_CONSTANT_String"), "declares field JVM_CONSTANT_String");
        check(fs.contains("JVM_CONSTANT_StringIndex"), "declares field JVM_CONSTANT_StringIndex");
        check(fs.contains("JVM_CONSTANT_Unicode"), "declares field JVM_CONSTANT_Unicode");
        check(fs.contains("JVM_CONSTANT_UnresolvedClass"), "declares field JVM_CONSTANT_UnresolvedClass");
        check(fs.contains("JVM_CONSTANT_UnresolvedClassInError"), "declares field JVM_CONSTANT_UnresolvedClassInError");
        check(fs.contains("JVM_CONSTANT_Utf8"), "declares field JVM_CONSTANT_Utf8");
        check(fs.contains("JVM_REF_getField"), "declares field JVM_REF_getField");
        check(fs.contains("JVM_REF_getStatic"), "declares field JVM_REF_getStatic");
        check(fs.contains("JVM_REF_invokeInterface"), "declares field JVM_REF_invokeInterface");
        check(fs.contains("JVM_REF_invokeSpecial"), "declares field JVM_REF_invokeSpecial");
        check(fs.contains("JVM_REF_invokeStatic"), "declares field JVM_REF_invokeStatic");
        check(fs.contains("JVM_REF_invokeVirtual"), "declares field JVM_REF_invokeVirtual");
        check(fs.contains("JVM_REF_newInvokeSpecial"), "declares field JVM_REF_newInvokeSpecial");
        check(fs.contains("JVM_REF_putField"), "declares field JVM_REF_putField");
        check(fs.contains("JVM_REF_putStatic"), "declares field JVM_REF_putStatic");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "byte"), "declares ctor(byte)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
