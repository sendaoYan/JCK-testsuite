/*
 * @test
 * @summary sun.jvm.hotspot.oops.Method conformance: hierarchy and declared members via reflection.
 * @run main MethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Method");
        check(c.getName().equals("sun.jvm.hotspot.oops.Method"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Metadata"), "superclass sun.jvm.hotspot.oops.Metadata");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("classInitializerName"), "declares classInitializerName");
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("externalNameAndSignature"), "declares externalNameAndSignature");
        check(ms.contains("getAccessFlags"), "declares getAccessFlags");
        check(ms.contains("getAccessFlagsObj"), "declares getAccessFlagsObj");
        check(ms.contains("getBackedgeCount"), "declares getBackedgeCount");
        check(ms.contains("getByteCode"), "declares getByteCode");
        check(ms.contains("getBytecodeByteArg"), "declares getBytecodeByteArg");
        check(ms.contains("getBytecodeIntArg"), "declares getBytecodeIntArg");
        check(ms.contains("getBytecodeOrBPAt"), "declares getBytecodeOrBPAt");
        check(ms.contains("getBytecodeShortArg"), "declares getBytecodeShortArg");
        check(ms.contains("getCheckedExceptions"), "declares getCheckedExceptions");
        check(ms.contains("getCodeSize"), "declares getCodeSize");
        check(ms.contains("getConstMethod"), "declares getConstMethod");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getExceptionTable"), "declares getExceptionTable");
        check(ms.contains("getGenericSignature"), "declares getGenericSignature");
        check(ms.contains("getGenericSignatureIndex"), "declares getGenericSignatureIndex");
        check(ms.contains("getInvocationCount"), "declares getInvocationCount");
        check(ms.contains("getLineNumberFromBCI"), "declares getLineNumberFromBCI");
        check(ms.contains("getLineNumberTable"), "declares getLineNumberTable");
        check(ms.contains("getLocalVariableName"), "declares getLocalVariableName");
        check(ms.contains("getLocalVariableTable"), "declares getLocalVariableTable");
        check(ms.contains("getMaskFor"), "declares getMaskFor");
        check(ms.contains("getMaxLocals"), "declares getMaxLocals");
        check(ms.contains("getMaxStack"), "declares getMaxStack");
        check(ms.contains("getMethodCounters"), "declares getMethodCounters");
        check(ms.contains("getMethodData"), "declares getMethodData");
        check(ms.contains("getMethodHolder"), "declares getMethodHolder");
        check(ms.contains("getMethodSize"), "declares getMethodSize");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameIndex"), "declares getNameIndex");
        check(ms.contains("getNativeIntArg"), "declares getNativeIntArg");
        check(ms.contains("getNativeMethod"), "declares getNativeMethod");
        check(ms.contains("getNativeShortArg"), "declares getNativeShortArg");
        check(ms.contains("getOrigBytecodeAt"), "declares getOrigBytecodeAt");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getSignatureIndex"), "declares getSignatureIndex");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSizeOfParameters"), "declares getSizeOfParameters");
        check(ms.contains("getVtableIndex"), "declares getVtableIndex");
        check(ms.contains("hasCheckedExceptions"), "declares hasCheckedExceptions");
        check(ms.contains("hasExceptionTable"), "declares hasExceptionTable");
        check(ms.contains("hasLineNumberTable"), "declares hasLineNumberTable");
        check(ms.contains("hasLocalVariableTable"), "declares hasLocalVariableTable");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("interpreterInvocationCount"), "declares interpreterInvocationCount");
        check(ms.contains("interpreterThrowoutCount"), "declares interpreterThrowoutCount");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isBridge"), "declares isBridge");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isObsolete"), "declares isObsolete");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isStaticInitializer"), "declares isStaticInitializer");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isVarArgs"), "declares isVarArgs");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("objectInitializerName"), "declares objectInitializerName");
        check(ms.contains("printValueOn"), "declares printValueOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessFlags"), "declares field accessFlags");
        check(fs.contains("bytecodeOffset"), "declares field bytecodeOffset");
        check(fs.contains("classInitializerName"), "declares field classInitializerName");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("constMethod"), "declares field constMethod");
        check(fs.contains("methodCounters"), "declares field methodCounters");
        check(fs.contains("methodData"), "declares field methodData");
        check(fs.contains("methodSize"), "declares field methodSize");
        check(fs.contains("objectInitializerName"), "declares field objectInitializerName");
        check(fs.contains("vtableIndex"), "declares field vtableIndex");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
