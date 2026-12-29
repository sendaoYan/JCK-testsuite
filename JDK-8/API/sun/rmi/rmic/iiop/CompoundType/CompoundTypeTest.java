/*
 * @test
 * @summary sun.rmi.rmic.iiop.CompoundType conformance: hierarchy and declared members via reflection.
 * @run main CompoundTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompoundTypeTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.CompoundType");
        check(c.getName().equals("sun.rmi.rmic.iiop.CompoundType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.iiop.Type"), "superclass sun.rmi.rmic.iiop.Type");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllMembers"), "declares addAllMembers");
        check(ms.contains("addAllMethods"), "declares addAllMethods");
        check(ms.contains("addConformingConstants"), "declares addConformingConstants");
        check(ms.contains("addNonRemoteInterfaces"), "declares addNonRemoteInterfaces");
        check(ms.contains("addRemoteInterfaces"), "declares addRemoteInterfaces");
        check(ms.contains("addTypes"), "declares addTypes");
        check(ms.contains("assertNotImpl"), "declares assertNotImpl");
        check(ms.contains("destroy"), "declares destroy");
        check(ms.contains("forCompound"), "declares forCompound");
        check(ms.contains("getClassDeclaration"), "declares getClassDeclaration");
        check(ms.contains("getClassDefinition"), "declares getClassDefinition");
        check(ms.contains("getIDLExceptionName"), "declares getIDLExceptionName");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getMembers"), "declares getMembers");
        check(ms.contains("getMethodExceptions"), "declares getMethodExceptions");
        check(ms.contains("getMethods"), "declares getMethods");
        check(ms.contains("getQualifiedIDLExceptionName"), "declares getQualifiedIDLExceptionName");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("getVisibilityString"), "declares getVisibilityString");
        check(ms.contains("inheritsFrom"), "declares inheritsFrom");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isAbstractBase"), "declares isAbstractBase");
        check(ms.contains("isBoxed"), "declares isBoxed");
        check(ms.contains("isCORBAObject"), "declares isCORBAObject");
        check(ms.contains("isCORBAUserException"), "declares isCORBAUserException");
        check(ms.contains("isCheckedException"), "declares isCheckedException");
        check(ms.contains("isConformingConstantType"), "declares isConformingConstantType");
        check(ms.contains("isConformingRemoteMethod"), "declares isConformingRemoteMethod");
        check(ms.contains("isException"), "declares isException");
        check(ms.contains("isIDLEntity"), "declares isIDLEntity");
        check(ms.contains("isIDLEntityException"), "declares isIDLEntityException");
        check(ms.contains("isRemoteException"), "declares isRemoteException");
        check(ms.contains("isRemoteExceptionOrSubclass"), "declares isRemoteExceptionOrSubclass");
        check(ms.contains("isValueBase"), "declares isValueBase");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("makeType"), "declares makeType");
        check(ms.contains("printExtends"), "declares printExtends");
        check(ms.contains("printImplements"), "declares printImplements");
        check(ms.contains("printMembers"), "declares printMembers");
        check(ms.contains("printMethod"), "declares printMethod");
        check(ms.contains("printMethods"), "declares printMethods");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("swapInvalidTypes"), "declares swapInvalidTypes");
        check(ms.contains("updateParentClassMethods"), "declares updateParentClassMethods");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classDecl"), "declares field classDecl");
        check(fs.contains("classDef"), "declares field classDef");
        check(fs.contains("idlExceptionName"), "declares field idlExceptionName");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("isAbstractBase"), "declares field isAbstractBase");
        check(fs.contains("isCORBAObject"), "declares field isCORBAObject");
        check(fs.contains("isCORBAUserException"), "declares field isCORBAUserException");
        check(fs.contains("isCheckedException"), "declares field isCheckedException");
        check(fs.contains("isException"), "declares field isException");
        check(fs.contains("isIDLEntity"), "declares field isIDLEntity");
        check(fs.contains("isRemoteExceptionOrSubclass"), "declares field isRemoteExceptionOrSubclass");
        check(fs.contains("isValueBase"), "declares field isValueBase");
        check(fs.contains("members"), "declares field members");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("qualifiedIDLExceptionName"), "declares field qualifiedIDLExceptionName");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "int", "sun.tools.java.ClassDefinition"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,int,sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.rmi.rmic.iiop.ContextStack", "sun.tools.java.ClassDefinition", "int"), "declares ctor(sun.rmi.rmic.iiop.ContextStack,sun.tools.java.ClassDefinition,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
