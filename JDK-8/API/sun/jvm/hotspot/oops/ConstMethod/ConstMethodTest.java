/*
 * @test
 * @summary sun.jvm.hotspot.oops.ConstMethod conformance: hierarchy and declared members via reflection.
 * @run main ConstMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstMethodTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ConstMethod");
        check(c.getName().equals("sun.jvm.hotspot.oops.ConstMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getByteCode"), "declares getByteCode");
        check(ms.contains("getBytecodeByteArg"), "declares getBytecodeByteArg");
        check(ms.contains("getBytecodeIntArg"), "declares getBytecodeIntArg");
        check(ms.contains("getBytecodeOrBPAt"), "declares getBytecodeOrBPAt");
        check(ms.contains("getBytecodeShortArg"), "declares getBytecodeShortArg");
        check(ms.contains("getCheckedExceptions"), "declares getCheckedExceptions");
        check(ms.contains("getCheckedExceptionsLength"), "declares getCheckedExceptionsLength");
        check(ms.contains("getCodeSize"), "declares getCodeSize");
        check(ms.contains("getConstMethodSize"), "declares getConstMethodSize");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getExceptionTable"), "declares getExceptionTable");
        check(ms.contains("getExceptionTableLength"), "declares getExceptionTableLength");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getGenericSignature"), "declares getGenericSignature");
        check(ms.contains("getGenericSignatureIndex"), "declares getGenericSignatureIndex");
        check(ms.contains("getIdNum"), "declares getIdNum");
        check(ms.contains("getLineNumberFromBCI"), "declares getLineNumberFromBCI");
        check(ms.contains("getLineNumberTable"), "declares getLineNumberTable");
        check(ms.contains("getLineNumberTableLength"), "declares getLineNumberTableLength");
        check(ms.contains("getLocalVariableName"), "declares getLocalVariableName");
        check(ms.contains("getLocalVariableTable"), "declares getLocalVariableTable");
        check(ms.contains("getLocalVariableTableLength"), "declares getLocalVariableTableLength");
        check(ms.contains("getMaxLocals"), "declares getMaxLocals");
        check(ms.contains("getMaxStack"), "declares getMaxStack");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMethodParametersLength"), "declares getMethodParametersLength");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameIndex"), "declares getNameIndex");
        check(ms.contains("getNativeIntArg"), "declares getNativeIntArg");
        check(ms.contains("getNativeShortArg"), "declares getNativeShortArg");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getSignatureIndex"), "declares getSignatureIndex");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSizeOfParameters"), "declares getSizeOfParameters");
        check(ms.contains("hasCheckedExceptions"), "declares hasCheckedExceptions");
        check(ms.contains("hasDefaultAnnotations"), "declares hasDefaultAnnotations");
        check(ms.contains("hasExceptionTable"), "declares hasExceptionTable");
        check(ms.contains("hasGenericSignature"), "declares hasGenericSignature");
        check(ms.contains("hasLineNumberTable"), "declares hasLineNumberTable");
        check(ms.contains("hasLocalVariableTable"), "declares hasLocalVariableTable");
        check(ms.contains("hasMethodAnnotations"), "declares hasMethodAnnotations");
        check(ms.contains("hasMethodParameters"), "declares hasMethodParameters");
        check(ms.contains("hasParameterAnnotations"), "declares hasParameterAnnotations");
        check(ms.contains("hasTypeAnnotations"), "declares hasTypeAnnotations");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("offsetOfCheckedExceptions"), "declares offsetOfCheckedExceptions");
        check(ms.contains("offsetOfCheckedExceptionsLength"), "declares offsetOfCheckedExceptionsLength");
        check(ms.contains("offsetOfCodeEnd"), "declares offsetOfCodeEnd");
        check(ms.contains("offsetOfCompressedLineNumberTable"), "declares offsetOfCompressedLineNumberTable");
        check(ms.contains("offsetOfExceptionTable"), "declares offsetOfExceptionTable");
        check(ms.contains("offsetOfExceptionTableLength"), "declares offsetOfExceptionTableLength");
        check(ms.contains("offsetOfGenericSignatureIndex"), "declares offsetOfGenericSignatureIndex");
        check(ms.contains("offsetOfLastU2Element"), "declares offsetOfLastU2Element");
        check(ms.contains("offsetOfLocalVariableTable"), "declares offsetOfLocalVariableTable");
        check(ms.contains("offsetOfLocalVariableTableLength"), "declares offsetOfLocalVariableTableLength");
        check(ms.contains("offsetOfMethodParameters"), "declares offsetOfMethodParameters");
        check(ms.contains("offsetOfMethodParametersLength"), "declares offsetOfMethodParametersLength");
        check(ms.contains("printValueOn"), "declares printValueOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HAS_CHECKED_EXCEPTIONS"), "declares field HAS_CHECKED_EXCEPTIONS");
        check(fs.contains("HAS_DEFAULT_ANNOTATIONS"), "declares field HAS_DEFAULT_ANNOTATIONS");
        check(fs.contains("HAS_EXCEPTION_TABLE"), "declares field HAS_EXCEPTION_TABLE");
        check(fs.contains("HAS_GENERIC_SIGNATURE"), "declares field HAS_GENERIC_SIGNATURE");
        check(fs.contains("HAS_LINENUMBER_TABLE"), "declares field HAS_LINENUMBER_TABLE");
        check(fs.contains("HAS_LOCALVARIABLE_TABLE"), "declares field HAS_LOCALVARIABLE_TABLE");
        check(fs.contains("HAS_METHOD_ANNOTATIONS"), "declares field HAS_METHOD_ANNOTATIONS");
        check(fs.contains("HAS_METHOD_PARAMETERS"), "declares field HAS_METHOD_PARAMETERS");
        check(fs.contains("HAS_PARAMETER_ANNOTATIONS"), "declares field HAS_PARAMETER_ANNOTATIONS");
        check(fs.contains("HAS_TYPE_ANNOTATIONS"), "declares field HAS_TYPE_ANNOTATIONS");
        check(fs.contains("bytecodeOffset"), "declares field bytecodeOffset");
        check(fs.contains("checkedExceptionElementSize"), "declares field checkedExceptionElementSize");
        check(fs.contains("codeSize"), "declares field codeSize");
        check(fs.contains("constMethodSize"), "declares field constMethodSize");
        check(fs.contains("constants"), "declares field constants");
        check(fs.contains("exceptionTableElementSize"), "declares field exceptionTableElementSize");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("idnum"), "declares field idnum");
        check(fs.contains("localVariableTableElementSize"), "declares field localVariableTableElementSize");
        check(fs.contains("maxLocals"), "declares field maxLocals");
        check(fs.contains("maxStack"), "declares field maxStack");
        check(fs.contains("methodParametersElementSize"), "declares field methodParametersElementSize");
        check(fs.contains("nameIndex"), "declares field nameIndex");
        check(fs.contains("signatureIndex"), "declares field signatureIndex");
        check(fs.contains("sizeOfParameters"), "declares field sizeOfParameters");
        check(fs.contains("sizeofShort"), "declares field sizeofShort");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
