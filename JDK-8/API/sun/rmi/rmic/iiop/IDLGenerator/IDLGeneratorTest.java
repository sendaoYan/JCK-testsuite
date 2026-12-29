/*
 * @test
 * @summary sun.rmi.rmic.iiop.IDLGenerator conformance: hierarchy and declared members via reflection.
 * @run main IDLGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IDLGeneratorTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.IDLGenerator");
        check(c.getName().equals("sun.rmi.rmic.iiop.IDLGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.Generator"), "superclass sun.rmi.rmic.iiop.Generator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accumulateReferences"), "declares accumulateReferences");
        check(ms.contains("addReference"), "declares addReference");
        check(ms.contains("getAllReferencesFor"), "declares getAllReferencesFor");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getData"), "declares getData");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getFileNameExtensionFor"), "declares getFileNameExtensionFor");
        check(ms.contains("getIDLModuleNames"), "declares getIDLModuleNames");
        check(ms.contains("getInheritance"), "declares getInheritance");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getMemberReferences"), "declares getMemberReferences");
        check(ms.contains("getMethodReferences"), "declares getMethodReferences");
        check(ms.contains("getMethods"), "declares getMethods");
        check(ms.contains("getOutputId"), "declares getOutputId");
        check(ms.contains("getOutputTypesFor"), "declares getOutputTypesFor");
        check(ms.contains("getQualifiedIDLName"), "declares getQualifiedIDLName");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getTopType"), "declares getTopType");
        check(ms.contains("isIDLGeneratedFor"), "declares isIDLGeneratedFor");
        check(ms.contains("isSpecialReference"), "declares isSpecialReference");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("parseNonConforming"), "declares parseNonConforming");
        check(ms.contains("requireNewInstance"), "declares requireNewInstance");
        check(ms.contains("stripJavaPackage"), "declares stripJavaPackage");
        check(ms.contains("translateJavaPackage"), "declares translateJavaPackage");
        check(ms.contains("unEsc"), "declares unEsc");
        check(ms.contains("writeAttribute"), "declares writeAttribute");
        check(ms.contains("writeBanner"), "declares writeBanner");
        check(ms.contains("writeBoxedIDL"), "declares writeBoxedIDL");
        check(ms.contains("writeBoxedRMIIncludes"), "declares writeBoxedRMIIncludes");
        check(ms.contains("writeConstant"), "declares writeConstant");
        check(ms.contains("writeData"), "declares writeData");
        check(ms.contains("writeEndif"), "declares writeEndif");
        check(ms.contains("writeEpilog"), "declares writeEpilog");
        check(ms.contains("writeException"), "declares writeException");
        check(ms.contains("writeForwardReference"), "declares writeForwardReference");
        check(ms.contains("writeForwardReferences"), "declares writeForwardReferences");
        check(ms.contains("writeIDLEntity"), "declares writeIDLEntity");
        check(ms.contains("writeIDLEntityIncludes"), "declares writeIDLEntityIncludes");
        check(ms.contains("writeIfndef"), "declares writeIfndef");
        check(ms.contains("writeImplementation"), "declares writeImplementation");
        check(ms.contains("writeIncOrb"), "declares writeIncOrb");
        check(ms.contains("writeInclude"), "declares writeInclude");
        check(ms.contains("writeIncludes"), "declares writeIncludes");
        check(ms.contains("writeInheritedIncludes"), "declares writeInheritedIncludes");
        check(ms.contains("writeInherits"), "declares writeInherits");
        check(ms.contains("writeJavaIoExternalizable"), "declares writeJavaIoExternalizable");
        check(ms.contains("writeJavaIoSerializable"), "declares writeJavaIoSerializable");
        check(ms.contains("writeJavaLangObject"), "declares writeJavaLangObject");
        check(ms.contains("writeJavaRmiRemote"), "declares writeJavaRmiRemote");
        check(ms.contains("writeMethod"), "declares writeMethod");
        check(ms.contains("writeModule1"), "declares writeModule1");
        check(ms.contains("writeModule2"), "declares writeModule2");
        check(ms.contains("writeNCType"), "declares writeNCType");
        check(ms.contains("writeOutputFor"), "declares writeOutputFor");
        check(ms.contains("writeProlog"), "declares writeProlog");
        check(ms.contains("writeRemote"), "declares writeRemote");
        check(ms.contains("writeRepositoryID"), "declares writeRepositoryID");
        check(ms.contains("writeSequence"), "declares writeSequence");
        check(ms.contains("writeSpecial"), "declares writeSpecial");
        check(ms.contains("writeValue"), "declares writeValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("forValuetype"), "declares field forValuetype");
        check(fs.contains("ifHash"), "declares field ifHash");
        check(fs.contains("imHash"), "declares field imHash");
        check(fs.contains("isException"), "declares field isException");
        check(fs.contains("isForward"), "declares field isForward");
        check(fs.contains("isThrown"), "declares field isThrown");
        check(fs.contains("valueMethods"), "declares field valueMethods");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
