/*
 * @test
 * @summary sun.jvm.hotspot.oops.InstanceKlass conformance: hierarchy and declared members via reflection.
 * @run main InstanceKlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InstanceKlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.InstanceKlass");
        check(c.getName().equals("sun.jvm.hotspot.oops.InstanceKlass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Klass"), "superclass sun.jvm.hotspot.oops.Klass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arrayKlassImpl"), "declares arrayKlassImpl");
        check(ms.contains("computeModifierFlags"), "declares computeModifierFlags");
        check(ms.contains("computeSubtypeOf"), "declares computeSubtypeOf");
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("findField"), "declares findField");
        check(ms.contains("findFieldDbg"), "declares findFieldDbg");
        check(ms.contains("findInterfaceField"), "declares findInterfaceField");
        check(ms.contains("findLocalField"), "declares findLocalField");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("getAllFields"), "declares getAllFields");
        check(ms.contains("getAllFieldsCount"), "declares getAllFieldsCount");
        check(ms.contains("getArrayKlasses"), "declares getArrayKlasses");
        check(ms.contains("getBreakpoints"), "declares getBreakpoints");
        check(ms.contains("getClassLoader"), "declares getClassLoader");
        check(ms.contains("getClassLoaderData"), "declares getClassLoaderData");
        check(ms.contains("getClassStatus"), "declares getClassStatus");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getDirectImplementedInterfaces"), "declares getDirectImplementedInterfaces");
        check(ms.contains("getFieldAccessFlags"), "declares getFieldAccessFlags");
        check(ms.contains("getFieldByIndex"), "declares getFieldByIndex");
        check(ms.contains("getFieldGenericSignature"), "declares getFieldGenericSignature");
        check(ms.contains("getFieldGenericSignatureIndex"), "declares getFieldGenericSignatureIndex");
        check(ms.contains("getFieldInitialValueIndex"), "declares getFieldInitialValueIndex");
        check(ms.contains("getFieldName"), "declares getFieldName");
        check(ms.contains("getFieldNameIndex"), "declares getFieldNameIndex");
        check(ms.contains("getFieldOffset"), "declares getFieldOffset");
        check(ms.contains("getFieldSignature"), "declares getFieldSignature");
        check(ms.contains("getFieldSignatureIndex"), "declares getFieldSignatureIndex");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getGenericSignature"), "declares getGenericSignature");
        check(ms.contains("getHeaderSize"), "declares getHeaderSize");
        check(ms.contains("getImmediateFields"), "declares getImmediateFields");
        check(ms.contains("getImmediateMethods"), "declares getImmediateMethods");
        check(ms.contains("getInitState"), "declares getInitState");
        check(ms.contains("getInitStateAsInt"), "declares getInitStateAsInt");
        check(ms.contains("getInnerClasses"), "declares getInnerClasses");
        check(ms.contains("getIsMarkedDependent"), "declares getIsMarkedDependent");
        check(ms.contains("getItableLen"), "declares getItableLen");
        check(ms.contains("getJavaFieldsCount"), "declares getJavaFieldsCount");
        check(ms.contains("getJavaSuper"), "declares getJavaSuper");
        check(ms.contains("getLocalInterfaces"), "declares getLocalInterfaces");
        check(ms.contains("getMethodOrdering"), "declares getMethodOrdering");
        check(ms.contains("getMethods"), "declares getMethods");
        check(ms.contains("getNonstaticFieldSize"), "declares getNonstaticFieldSize");
        check(ms.contains("getNonstaticOopMapSize"), "declares getNonstaticOopMapSize");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSizeHelper"), "declares getSizeHelper");
        check(ms.contains("getSourceDebugExtension"), "declares getSourceDebugExtension");
        check(ms.contains("getSourceFileName"), "declares getSourceFileName");
        check(ms.contains("getStaticFields"), "declares getStaticFields");
        check(ms.contains("getStaticOopFieldCount"), "declares getStaticOopFieldCount");
        check(ms.contains("getTransitiveInterfaces"), "declares getTransitiveInterfaces");
        check(ms.contains("getVtableLen"), "declares getVtableLen");
        check(ms.contains("implementsInterface"), "declares implementsInterface");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isBeingInitialized"), "declares isBeingInitialized");
        check(ms.contains("isInErrorState"), "declares isInErrorState");
        check(ms.contains("isInInnerClasses"), "declares isInInnerClasses");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isInnerClassName"), "declares isInnerClassName");
        check(ms.contains("isInnerOrLocalClassName"), "declares isInnerOrLocalClassName");
        check(ms.contains("isLinked"), "declares isLinked");
        check(ms.contains("isLoaded"), "declares isLoaded");
        check(ms.contains("isNotInitialized"), "declares isNotInitialized");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("iterateNonStaticFields"), "declares iterateNonStaticFields");
        check(ms.contains("iterateStaticFields"), "declares iterateStaticFields");
        check(ms.contains("iterateStaticFieldsInternal"), "declares iterateStaticFieldsInternal");
        check(ms.contains("linearSearch"), "declares linearSearch");
        check(ms.contains("majorVersion"), "declares majorVersion");
        check(ms.contains("minorVersion"), "declares minorVersion");
        check(ms.contains("newField"), "declares newField");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("visitField"), "declares visitField");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACCESS_FLAGS_OFFSET"), "declares field ACCESS_FLAGS_OFFSET");
        check(fs.contains("CLASS_STATE_ALLOCATED"), "declares field CLASS_STATE_ALLOCATED");
        check(fs.contains("CLASS_STATE_BEING_INITIALIZED"), "declares field CLASS_STATE_BEING_INITIALIZED");
        check(fs.contains("CLASS_STATE_FULLY_INITIALIZED"), "declares field CLASS_STATE_FULLY_INITIALIZED");
        check(fs.contains("CLASS_STATE_INITIALIZATION_ERROR"), "declares field CLASS_STATE_INITIALIZATION_ERROR");
        check(fs.contains("CLASS_STATE_LINKED"), "declares field CLASS_STATE_LINKED");
        check(fs.contains("CLASS_STATE_LOADED"), "declares field CLASS_STATE_LOADED");
        check(fs.contains("FIELDINFO_TAG_MASK"), "declares field FIELDINFO_TAG_MASK");
        check(fs.contains("FIELDINFO_TAG_OFFSET"), "declares field FIELDINFO_TAG_OFFSET");
        check(fs.contains("FIELDINFO_TAG_SIZE"), "declares field FIELDINFO_TAG_SIZE");
        check(fs.contains("FIELD_SLOTS"), "declares field FIELD_SLOTS");
        check(fs.contains("HIGH_OFFSET"), "declares field HIGH_OFFSET");
        check(fs.contains("INITVAL_INDEX_OFFSET"), "declares field INITVAL_INDEX_OFFSET");
        check(fs.contains("LOW_OFFSET"), "declares field LOW_OFFSET");
        check(fs.contains("NAME_INDEX_OFFSET"), "declares field NAME_INDEX_OFFSET");
        check(fs.contains("SIGNATURE_INDEX_OFFSET"), "declares field SIGNATURE_INDEX_OFFSET");
        check(fs.contains("arrayKlasses"), "declares field arrayKlasses");
        check(fs.contains("breakpoints"), "declares field breakpoints");
        check(fs.contains("classLoaderData"), "declares field classLoaderData");
        check(fs.contains("constants"), "declares field constants");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("genericSignatureIndex"), "declares field genericSignatureIndex");
        check(fs.contains("headerSize"), "declares field headerSize");
        check(fs.contains("initState"), "declares field initState");
        check(fs.contains("innerClasses"), "declares field innerClasses");
        check(fs.contains("isMarkedDependent"), "declares field isMarkedDependent");
        check(fs.contains("itableLen"), "declares field itableLen");
        check(fs.contains("javaFieldsCount"), "declares field javaFieldsCount");
        check(fs.contains("localInterfaces"), "declares field localInterfaces");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("methodOrdering"), "declares field methodOrdering");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("nonstaticFieldSize"), "declares field nonstaticFieldSize");
        check(fs.contains("nonstaticOopMapSize"), "declares field nonstaticOopMapSize");
        check(fs.contains("sourceDebugExtension"), "declares field sourceDebugExtension");
        check(fs.contains("sourceFileNameIndex"), "declares field sourceFileNameIndex");
        check(fs.contains("staticFieldSize"), "declares field staticFieldSize");
        check(fs.contains("staticOopFieldCount"), "declares field staticOopFieldCount");
        check(fs.contains("transitiveInterfaces"), "declares field transitiveInterfaces");
        check(fs.contains("vtableLen"), "declares field vtableLen");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
