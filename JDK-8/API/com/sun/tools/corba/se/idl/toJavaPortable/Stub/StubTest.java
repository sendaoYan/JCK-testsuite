/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.Stub conformance: hierarchy and declared members via reflection.
 * @run main StubTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StubTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.Stub");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.Stub"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.toJavaPortable.AuxGen"), "implements com.sun.tools.corba.se.idl.toJavaPortable.AuxGen");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addMethod"), "declares addMethod");
        check(ms.contains("buildIDList"), "declares buildIDList");
        check(ms.contains("buildMethodList"), "declares buildMethodList");
        check(ms.contains("closeStream"), "declares closeStream");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("init"), "declares init");
        check(ms.contains("openStream"), "declares openStream");
        check(ms.contains("writeBody"), "declares writeBody");
        check(ms.contains("writeCORBAObjectMethods"), "declares writeCORBAObjectMethods");
        check(ms.contains("writeClassDeclaration"), "declares writeClassDeclaration");
        check(ms.contains("writeClosing"), "declares writeClosing");
        check(ms.contains("writeCtors"), "declares writeCtors");
        check(ms.contains("writeHeading"), "declares writeHeading");
        check(ms.contains("writeIDs"), "declares writeIDs");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeSerializationMethods"), "declares writeSerializationMethods");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classSuffix"), "declares field classSuffix");
        check(fs.contains("i"), "declares field i");
        check(fs.contains("isAbstract"), "declares field isAbstract");
        check(fs.contains("localStub"), "declares field localStub");
        check(fs.contains("methodList"), "declares field methodList");
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
