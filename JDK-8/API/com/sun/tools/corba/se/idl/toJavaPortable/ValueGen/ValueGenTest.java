/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.ValueGen conformance: hierarchy and declared members via reflection.
 * @run main ValueGenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ValueGenTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.ValueGen");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.ValueGen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.ValueGen"), "implements com.sun.tools.corba.se.idl.ValueGen");
        check(in.contains("com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator"), "implements com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("closeStream"), "declares closeStream");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateHelper"), "declares generateHelper");
        check(ms.contains("generateHolder"), "declares generateHolder");
        check(ms.contains("generateTie"), "declares generateTie");
        check(ms.contains("getConcreteBaseTypeCode"), "declares getConcreteBaseTypeCode");
        check(ms.contains("getValueModifier"), "declares getValueModifier");
        check(ms.contains("hasRepId"), "declares hasRepId");
        check(ms.contains("helperRead"), "declares helperRead");
        check(ms.contains("helperType"), "declares helperType");
        check(ms.contains("helperWrite"), "declares helperWrite");
        check(ms.contains("init"), "declares init");
        check(ms.contains("openStream"), "declares openStream");
        check(ms.contains("read"), "declares read");
        check(ms.contains("type"), "declares type");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeAbstract"), "declares writeAbstract");
        check(ms.contains("writeBody"), "declares writeBody");
        check(ms.contains("writeClosing"), "declares writeClosing");
        check(ms.contains("writeConstructor"), "declares writeConstructor");
        check(ms.contains("writeHeading"), "declares writeHeading");
        check(ms.contains("writeInitializers"), "declares writeInitializers");
        check(ms.contains("writeMembers"), "declares writeMembers");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeStreamableMethods"), "declares writeStreamableMethods");
        check(ms.contains("writeTruncatable"), "declares writeTruncatable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("emit"), "declares field emit");
        check(fs.contains("explicitDefaultInit"), "declares field explicitDefaultInit");
        check(fs.contains("factories"), "declares field factories");
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(fs.contains("v"), "declares field v");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
