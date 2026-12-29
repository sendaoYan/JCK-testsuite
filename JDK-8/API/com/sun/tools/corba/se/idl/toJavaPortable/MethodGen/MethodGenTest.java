/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.MethodGen conformance: hierarchy and declared members via reflection.
 * @run main MethodGenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodGenTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.MethodGen");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.MethodGen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.MethodGen"), "implements com.sun.tools.corba.se.idl.MethodGen");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dispatchSkeleton"), "declares dispatchSkeleton");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("interfaceMethod"), "declares interfaceMethod");
        check(ms.contains("isValueInitializer"), "declares isValueInitializer");
        check(ms.contains("localstub"), "declares localstub");
        check(ms.contains("passType"), "declares passType");
        check(ms.contains("serverMethodName"), "declares serverMethodName");
        check(ms.contains("skeleton"), "declares skeleton");
        check(ms.contains("stub"), "declares stub");
        check(ms.contains("writeCreateReply"), "declares writeCreateReply");
        check(ms.contains("writeDispatchCall"), "declares writeDispatchCall");
        check(ms.contains("writeExtract"), "declares writeExtract");
        check(ms.contains("writeInputStreamRead"), "declares writeInputStreamRead");
        check(ms.contains("writeInsert"), "declares writeInsert");
        check(ms.contains("writeLocalStubBody"), "declares writeLocalStubBody");
        check(ms.contains("writeMethodCall"), "declares writeMethodCall");
        check(ms.contains("writeMethodSignature"), "declares writeMethodSignature");
        check(ms.contains("writeOutputStreamWrite"), "declares writeOutputStreamWrite");
        check(ms.contains("writeParmType"), "declares writeParmType");
        check(ms.contains("writeSkeletonBody"), "declares writeSkeletonBody");
        check(ms.contains("writeStubBody"), "declares writeStubBody");
        check(ms.contains("writeStubBodyForLocalInvocation"), "declares writeStubBodyForLocalInvocation");
        check(ms.contains("writeType"), "declares writeType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRIBUTE_METHOD_PREFIX_LENGTH"), "declares field ATTRIBUTE_METHOD_PREFIX_LENGTH");
        check(fs.contains("FIVE_INDENT"), "declares field FIVE_INDENT");
        check(fs.contains("FOUR_INDENT"), "declares field FOUR_INDENT");
        check(fs.contains("ONE_INDENT"), "declares field ONE_INDENT");
        check(fs.contains("THREE_INDENT"), "declares field THREE_INDENT");
        check(fs.contains("TWO_INDENT"), "declares field TWO_INDENT");
        check(fs.contains("isAbstract"), "declares field isAbstract");
        check(fs.contains("localOptimization"), "declares field localOptimization");
        check(fs.contains("m"), "declares field m");
        check(fs.contains("methodIndex"), "declares field methodIndex");
        check(fs.contains("realName"), "declares field realName");
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
