/*
 * @test
 * @summary sun.rmi.rmic.RMIGenerator conformance: hierarchy and declared members via reflection.
 * @run main RMIGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RMIGeneratorTest {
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
        Class<?> c = load("sun.rmi.rmic.RMIGenerator");
        check(c.getName().equals("sun.rmi.rmic.RMIGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Generator"), "implements sun.rmi.rmic.Generator");
        check(in.contains("sun.rmi.rmic.RMIConstants"), "implements sun.rmi.rmic.RMIConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("computeUniqueCatchList"), "declares computeUniqueCatchList");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateNameFromType"), "declares generateNameFromType");
        check(ms.contains("nameMethodFields"), "declares nameMethodFields");
        check(ms.contains("nameParameters"), "declares nameParameters");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("sourceFileForClass"), "declares sourceFileForClass");
        check(ms.contains("unwrapArgumentCode"), "declares unwrapArgumentCode");
        check(ms.contains("wrapArgumentCode"), "declares wrapArgumentCode");
        check(ms.contains("writeInterfaceHash"), "declares writeInterfaceHash");
        check(ms.contains("writeMarshalArgument"), "declares writeMarshalArgument");
        check(ms.contains("writeMarshalArguments"), "declares writeMarshalArguments");
        check(ms.contains("writeMethodFieldDeclarations"), "declares writeMethodFieldDeclarations");
        check(ms.contains("writeMethodFieldInitializers"), "declares writeMethodFieldInitializers");
        check(ms.contains("writeOperationsArray"), "declares writeOperationsArray");
        check(ms.contains("writeSkeleton"), "declares writeSkeleton");
        check(ms.contains("writeSkeletonDispatchCase"), "declares writeSkeletonDispatchCase");
        check(ms.contains("writeStub"), "declares writeStub");
        check(ms.contains("writeStubConstructors"), "declares writeStubConstructors");
        check(ms.contains("writeStubMethod"), "declares writeStubMethod");
        check(ms.contains("writeUnmarshalArgument"), "declares writeUnmarshalArgument");
        check(ms.contains("writeUnmarshalArguments"), "declares writeUnmarshalArguments");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cdef"), "declares field cdef");
        check(fs.contains("defException"), "declares field defException");
        check(fs.contains("defRemoteException"), "declares field defRemoteException");
        check(fs.contains("defRuntimeException"), "declares field defRuntimeException");
        check(fs.contains("destDir"), "declares field destDir");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("methodFieldNames"), "declares field methodFieldNames");
        check(fs.contains("remoteClass"), "declares field remoteClass");
        check(fs.contains("remoteClassName"), "declares field remoteClassName");
        check(fs.contains("remoteMethods"), "declares field remoteMethods");
        check(fs.contains("skeletonClassName"), "declares field skeletonClassName");
        check(fs.contains("skeletonFile"), "declares field skeletonFile");
        check(fs.contains("stubClassName"), "declares field stubClassName");
        check(fs.contains("stubFile"), "declares field stubFile");
        check(fs.contains("version"), "declares field version");
        check(fs.contains("versionOptions"), "declares field versionOptions");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.rmi.rmic.BatchEnvironment", "sun.tools.java.ClassDefinition", "java.io.File", "sun.rmi.rmic.RemoteClass", "int"), "declares ctor(sun.rmi.rmic.BatchEnvironment,sun.tools.java.ClassDefinition,java.io.File,sun.rmi.rmic.RemoteClass,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
