/*
 * @test
 * @summary jdk.nashorn.internal.codegen.types.Type conformance: hierarchy and declared members via reflection.
 * @run main TypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.types.Type");
        check(c.getName().equals("jdk.nashorn.internal.codegen.types.Type"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        check(in.contains("jdk.nashorn.internal.codegen.types.BytecodeOps"), "implements jdk.nashorn.internal.codegen.types.BytecodeOps");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("areEquivalent"), "declares areEquivalent");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("dup"), "declares dup");
        check(ms.contains("generic"), "declares generic");
        check(ms.contains("getBoxedType"), "declares getBoxedType");
        check(ms.contains("getBytecodeStackType"), "declares getBytecodeStackType");
        check(ms.contains("getDescriptor"), "declares getDescriptor");
        check(ms.contains("getInternalName"), "declares getInternalName");
        check(ms.contains("getInternalType"), "declares getInternalType");
        check(ms.contains("getMethodArguments"), "declares getMethodArguments");
        check(ms.contains("getMethodDescriptor"), "declares getMethodDescriptor");
        check(ms.contains("getMethodReturnType"), "declares getMethodReturnType");
        check(ms.contains("getShortDescriptor"), "declares getShortDescriptor");
        check(ms.contains("getShortSignatureDescriptor"), "declares getShortSignatureDescriptor");
        check(ms.contains("getSlots"), "declares getSlots");
        check(ms.contains("getTypeClass"), "declares getTypeClass");
        check(ms.contains("getWeight"), "declares getWeight");
        check(ms.contains("invokestatic"), "declares invokestatic");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isAssignableFrom"), "declares isAssignableFrom");
        check(ms.contains("isBoolean"), "declares isBoolean");
        check(ms.contains("isCategory2"), "declares isCategory2");
        check(ms.contains("isCharSequence"), "declares isCharSequence");
        check(ms.contains("isEquivalentTo"), "declares isEquivalentTo");
        check(ms.contains("isInteger"), "declares isInteger");
        check(ms.contains("isJSPrimitive"), "declares isJSPrimitive");
        check(ms.contains("isLong"), "declares isLong");
        check(ms.contains("isNumber"), "declares isNumber");
        check(ms.contains("isNumeric"), "declares isNumeric");
        check(ms.contains("isObject"), "declares isObject");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("isUnknown"), "declares isUnknown");
        check(ms.contains("loadEmpty"), "declares loadEmpty");
        check(ms.contains("lookupInternalType"), "declares lookupInternalType");
        check(ms.contains("narrowerThan"), "declares narrowerThan");
        check(ms.contains("narrowest"), "declares narrowest");
        check(ms.contains("nextWider"), "declares nextWider");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("putInCache"), "declares putInCache");
        check(ms.contains("readResolve"), "declares readResolve");
        check(ms.contains("readTypeMap"), "declares readTypeMap");
        check(ms.contains("swap"), "declares swap");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeFor"), "declares typeFor");
        check(ms.contains("weight"), "declares weight");
        check(ms.contains("widerThan"), "declares widerThan");
        check(ms.contains("widest"), "declares widest");
        check(ms.contains("widestReturnType"), "declares widestReturnType");
        check(ms.contains("writeTypeMap"), "declares writeTypeMap");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BOOTSTRAP"), "declares field BOOTSTRAP");
        check(fs.contains("CHARSEQUENCE"), "declares field CHARSEQUENCE");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("INTERNAL_TYPE_CACHE"), "declares field INTERNAL_TYPE_CACHE");
        check(fs.contains("INT_ARRAY"), "declares field INT_ARRAY");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("LONG_ARRAY"), "declares field LONG_ARRAY");
        check(fs.contains("MATHBOOTSTRAP"), "declares field MATHBOOTSTRAP");
        check(fs.contains("MAX_WEIGHT"), "declares field MAX_WEIGHT");
        check(fs.contains("MIN_WEIGHT"), "declares field MIN_WEIGHT");
        check(fs.contains("NUMBER"), "declares field NUMBER");
        check(fs.contains("NUMBER_ARRAY"), "declares field NUMBER_ARRAY");
        check(fs.contains("OBJECT"), "declares field OBJECT");
        check(fs.contains("OBJECT_ARRAY"), "declares field OBJECT_ARRAY");
        check(fs.contains("SCOPE"), "declares field SCOPE");
        check(fs.contains("SCRIPT_OBJECT"), "declares field SCRIPT_OBJECT");
        check(fs.contains("SLOT_2"), "declares field SLOT_2");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("THIS"), "declares field THIS");
        check(fs.contains("UNDEFINED"), "declares field UNDEFINED");
        check(fs.contains("UNKNOWN"), "declares field UNKNOWN");
        check(fs.contains("cache"), "declares field cache");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("descriptor"), "declares field descriptor");
        check(fs.contains("internalType"), "declares field internalType");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("slots"), "declares field slots");
        check(fs.contains("weight"), "declares field weight");
        check(hasCtor(c, "java.lang.String", "java.lang.Class", "int", "int"), "declares ctor(java.lang.String,java.lang.Class,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
