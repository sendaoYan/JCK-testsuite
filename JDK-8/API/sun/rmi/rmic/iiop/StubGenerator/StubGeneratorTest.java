/*
 * @test
 * @summary sun.rmi.rmic.iiop.StubGenerator conformance: hierarchy and declared members via reflection.
 * @run main StubGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StubGeneratorTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.StubGenerator");
        check(c.getName().equals("sun.rmi.rmic.iiop.StubGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.Generator"), "superclass sun.rmi.rmic.iiop.Generator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassInUse"), "declares addClassInUse");
        check(ms.contains("addClassesInUse"), "declares addClassesInUse");
        check(ms.contains("addNameInUse"), "declares addNameInUse");
        check(ms.contains("addNamesInUse"), "declares addNamesInUse");
        check(ms.contains("addRemoteInterfaces"), "declares addRemoteInterfaces");
        check(ms.contains("addStubInUse"), "declares addStubInUse");
        check(ms.contains("allocateResult"), "declares allocateResult");
        check(ms.contains("catchObjectNotActive"), "declares catchObjectNotActive");
        check(ms.contains("catchServantNotActive"), "declares catchServantNotActive");
        check(ms.contains("catchWrongPolicy"), "declares catchWrongPolicy");
        check(ms.contains("collectAllRemoteInterfaces"), "declares collectAllRemoteInterfaces");
        check(ms.contains("countRemote"), "declares countRemote");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getAllRemoteRepIDs"), "declares getAllRemoteRepIDs");
        check(ms.contains("getDirectRemoteInterfaces"), "declares getDirectRemoteInterfaces");
        check(ms.contains("getExceptionName"), "declares getExceptionName");
        check(ms.contains("getExceptionRepositoryID"), "declares getExceptionRepositoryID");
        check(ms.contains("getFileNameExtensionFor"), "declares getFileNameExtensionFor");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOutputTypesFor"), "declares getOutputTypesFor");
        check(ms.contains("getRepositoryID"), "declares getRepositoryID");
        check(ms.contains("getStringsHash"), "declares getStringsHash");
        check(ms.contains("getStubExceptions"), "declares getStubExceptions");
        check(ms.contains("getStubName"), "declares getStubName");
        check(ms.contains("getStubNameFor"), "declares getStubNameFor");
        check(ms.contains("getTieExceptions"), "declares getTieExceptions");
        check(ms.contains("getTopType"), "declares getTopType");
        check(ms.contains("getTypeCode"), "declares getTypeCode");
        check(ms.contains("getVariableName"), "declares getVariableName");
        check(ms.contains("implementsRemote"), "declares implementsRemote");
        check(ms.contains("mustCopy"), "declares mustCopy");
        check(ms.contains("needNewReadStreamClass"), "declares needNewReadStreamClass");
        check(ms.contains("needNewWriteStreamClass"), "declares needNewWriteStreamClass");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("parseNonConforming"), "declares parseNonConforming");
        check(ms.contains("requireNewInstance"), "declares requireNewInstance");
        check(ms.contains("setStandardClassesInUse"), "declares setStandardClassesInUse");
        check(ms.contains("testUtil"), "declares testUtil");
        check(ms.contains("writeCastArray"), "declares writeCastArray");
        check(ms.contains("writeCopyArguments"), "declares writeCopyArguments");
        check(ms.contains("writeIds"), "declares writeIds");
        check(ms.contains("writeLocalStubMethodBody"), "declares writeLocalStubMethodBody");
        check(ms.contains("writeMarshalArgument"), "declares writeMarshalArgument");
        check(ms.contains("writeMarshalArguments"), "declares writeMarshalArguments");
        check(ms.contains("writeNonLocalStubMethodBody"), "declares writeNonLocalStubMethodBody");
        check(ms.contains("writeOutputFor"), "declares writeOutputFor");
        check(ms.contains("writePackageAndImports"), "declares writePackageAndImports");
        check(ms.contains("writeStub"), "declares writeStub");
        check(ms.contains("writeStubMethod"), "declares writeStubMethod");
        check(ms.contains("writeTie"), "declares writeTie");
        check(ms.contains("writeTieMethod"), "declares writeTieMethod");
        check(ms.contains("writeUnmarshalArgument"), "declares writeUnmarshalArgument");
        check(ms.contains("write_tie__ids_method"), "declares write_tie__ids_method");
        check(ms.contains("write_tie_deactivate_method"), "declares write_tie_deactivate_method");
        check(ms.contains("write_tie_orb_method"), "declares write_tie_orb_method");
        check(ms.contains("write_tie_thisObject_method"), "declares write_tie_thisObject_method");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_POA_TIE_CLASS"), "declares field DEFAULT_POA_TIE_CLASS");
        check(fs.contains("DEFAULT_STUB_CLASS"), "declares field DEFAULT_STUB_CLASS");
        check(fs.contains("DEFAULT_TIE_CLASS"), "declares field DEFAULT_TIE_CLASS");
        check(fs.contains("DOUBLE_SLASH"), "declares field DOUBLE_SLASH");
        check(fs.contains("NO_IMPORT"), "declares field NO_IMPORT");
        check(fs.contains("POATie"), "declares field POATie");
        check(fs.contains("SINGLE_SLASH"), "declares field SINGLE_SLASH");
        check(fs.contains("castArray"), "declares field castArray");
        check(fs.contains("classesInUse"), "declares field classesInUse");
        check(fs.contains("currentClass"), "declares field currentClass");
        check(fs.contains("currentPackage"), "declares field currentPackage");
        check(fs.contains("emitPermissionCheck"), "declares field emitPermissionCheck");
        check(fs.contains("importCount"), "declares field importCount");
        check(fs.contains("imports"), "declares field imports");
        check(fs.contains("localStubs"), "declares field localStubs");
        check(fs.contains("namesInUse"), "declares field namesInUse");
        check(fs.contains("reverseIDs"), "declares field reverseIDs");
        check(fs.contains("standardPackage"), "declares field standardPackage");
        check(fs.contains("stubBaseClass"), "declares field stubBaseClass");
        check(fs.contains("tieBaseClass"), "declares field tieBaseClass");
        check(fs.contains("transactionalObjects"), "declares field transactionalObjects");
        check(fs.contains("useHash"), "declares field useHash");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
