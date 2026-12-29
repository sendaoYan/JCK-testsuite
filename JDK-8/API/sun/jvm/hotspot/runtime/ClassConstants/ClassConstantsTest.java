/*
 * @test
 * @summary sun.jvm.hotspot.runtime.ClassConstants conformance: hierarchy and declared members via reflection.
 * @run main ClassConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassConstantsTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.ClassConstants");
        check(c.getName().equals("sun.jvm.hotspot.runtime.ClassConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JVM_ACC_ABSTRACT"), "declares field JVM_ACC_ABSTRACT");
        check(fs.contains("JVM_ACC_ANNOTATION"), "declares field JVM_ACC_ANNOTATION");
        check(fs.contains("JVM_ACC_BRIDGE"), "declares field JVM_ACC_BRIDGE");
        check(fs.contains("JVM_ACC_ENUM"), "declares field JVM_ACC_ENUM");
        check(fs.contains("JVM_ACC_FIELD_ACCESS_WATCHED"), "declares field JVM_ACC_FIELD_ACCESS_WATCHED");
        check(fs.contains("JVM_ACC_FIELD_FLAGS"), "declares field JVM_ACC_FIELD_FLAGS");
        check(fs.contains("JVM_ACC_FIELD_HAS_GENERIC_SIGNATURE"), "declares field JVM_ACC_FIELD_HAS_GENERIC_SIGNATURE");
        check(fs.contains("JVM_ACC_FIELD_MODIFICATION_WATCHED"), "declares field JVM_ACC_FIELD_MODIFICATION_WATCHED");
        check(fs.contains("JVM_ACC_FINAL"), "declares field JVM_ACC_FINAL");
        check(fs.contains("JVM_ACC_HAS_CHECKED_EXCEPTIONS"), "declares field JVM_ACC_HAS_CHECKED_EXCEPTIONS");
        check(fs.contains("JVM_ACC_HAS_FINALIZER"), "declares field JVM_ACC_HAS_FINALIZER");
        check(fs.contains("JVM_ACC_HAS_JSRS"), "declares field JVM_ACC_HAS_JSRS");
        check(fs.contains("JVM_ACC_HAS_LINE_NUMBER_TABLE"), "declares field JVM_ACC_HAS_LINE_NUMBER_TABLE");
        check(fs.contains("JVM_ACC_HAS_LOCAL_VARIABLE_TABLE"), "declares field JVM_ACC_HAS_LOCAL_VARIABLE_TABLE");
        check(fs.contains("JVM_ACC_HAS_LOOPS"), "declares field JVM_ACC_HAS_LOOPS");
        check(fs.contains("JVM_ACC_HAS_MIRANDA_METHODS"), "declares field JVM_ACC_HAS_MIRANDA_METHODS");
        check(fs.contains("JVM_ACC_HAS_MONITOR_BYTECODES"), "declares field JVM_ACC_HAS_MONITOR_BYTECODES");
        check(fs.contains("JVM_ACC_HAS_VANILLA_CONSTRUCTOR"), "declares field JVM_ACC_HAS_VANILLA_CONSTRUCTOR");
        check(fs.contains("JVM_ACC_INTERFACE"), "declares field JVM_ACC_INTERFACE");
        check(fs.contains("JVM_ACC_IS_CLONEABLE"), "declares field JVM_ACC_IS_CLONEABLE");
        check(fs.contains("JVM_ACC_IS_OBSOLETE"), "declares field JVM_ACC_IS_OBSOLETE");
        check(fs.contains("JVM_ACC_LOOPS_FLAG_INIT"), "declares field JVM_ACC_LOOPS_FLAG_INIT");
        check(fs.contains("JVM_ACC_MONITOR_MATCH"), "declares field JVM_ACC_MONITOR_MATCH");
        check(fs.contains("JVM_ACC_NATIVE"), "declares field JVM_ACC_NATIVE");
        check(fs.contains("JVM_ACC_NOT_OSR_COMPILABLE"), "declares field JVM_ACC_NOT_OSR_COMPILABLE");
        check(fs.contains("JVM_ACC_PRIVATE"), "declares field JVM_ACC_PRIVATE");
        check(fs.contains("JVM_ACC_PROMOTED_FLAGS"), "declares field JVM_ACC_PROMOTED_FLAGS");
        check(fs.contains("JVM_ACC_PROTECTED"), "declares field JVM_ACC_PROTECTED");
        check(fs.contains("JVM_ACC_PUBLIC"), "declares field JVM_ACC_PUBLIC");
        check(fs.contains("JVM_ACC_QUEUED"), "declares field JVM_ACC_QUEUED");
        check(fs.contains("JVM_ACC_STATIC"), "declares field JVM_ACC_STATIC");
        check(fs.contains("JVM_ACC_STRICT"), "declares field JVM_ACC_STRICT");
        check(fs.contains("JVM_ACC_SUPER"), "declares field JVM_ACC_SUPER");
        check(fs.contains("JVM_ACC_SYNCHRONIZED"), "declares field JVM_ACC_SYNCHRONIZED");
        check(fs.contains("JVM_ACC_SYNTHETIC"), "declares field JVM_ACC_SYNTHETIC");
        check(fs.contains("JVM_ACC_TRANSIENT"), "declares field JVM_ACC_TRANSIENT");
        check(fs.contains("JVM_ACC_VARARGS"), "declares field JVM_ACC_VARARGS");
        check(fs.contains("JVM_ACC_VOLATILE"), "declares field JVM_ACC_VOLATILE");
        check(fs.contains("JVM_ACC_WRITTEN_FLAGS"), "declares field JVM_ACC_WRITTEN_FLAGS");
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
        check(fs.contains("JVM_RECOGNIZED_CLASS_MODIFIERS"), "declares field JVM_RECOGNIZED_CLASS_MODIFIERS");
        check(fs.contains("JVM_RECOGNIZED_FIELD_MODIFIERS"), "declares field JVM_RECOGNIZED_FIELD_MODIFIERS");
        check(fs.contains("JVM_RECOGNIZED_METHOD_MODIFIERS"), "declares field JVM_RECOGNIZED_METHOD_MODIFIERS");
        check(fs.contains("JVM_REF_getField"), "declares field JVM_REF_getField");
        check(fs.contains("JVM_REF_getStatic"), "declares field JVM_REF_getStatic");
        check(fs.contains("JVM_REF_invokeInterface"), "declares field JVM_REF_invokeInterface");
        check(fs.contains("JVM_REF_invokeSpecial"), "declares field JVM_REF_invokeSpecial");
        check(fs.contains("JVM_REF_invokeStatic"), "declares field JVM_REF_invokeStatic");
        check(fs.contains("JVM_REF_invokeVirtual"), "declares field JVM_REF_invokeVirtual");
        check(fs.contains("JVM_REF_newInvokeSpecial"), "declares field JVM_REF_newInvokeSpecial");
        check(fs.contains("JVM_REF_putField"), "declares field JVM_REF_putField");
        check(fs.contains("JVM_REF_putStatic"), "declares field JVM_REF_putStatic");
        check(fs.contains("MAJOR_VERSION"), "declares field MAJOR_VERSION");
        check(fs.contains("MAJOR_VERSION_OLD"), "declares field MAJOR_VERSION_OLD");
        check(fs.contains("MINOR_VERSION"), "declares field MINOR_VERSION");
        check(fs.contains("MINOR_VERSION_OLD"), "declares field MINOR_VERSION_OLD");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
