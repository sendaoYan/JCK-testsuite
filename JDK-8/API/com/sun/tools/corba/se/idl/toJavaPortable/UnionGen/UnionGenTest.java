/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.UnionGen conformance: hierarchy and declared members via reflection.
 * @run main UnionGenTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnionGenTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.UnionGen");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.UnionGen"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.UnionGen"), "implements com.sun.tools.corba.se.idl.UnionGen");
        check(in.contains("com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator"), "implements com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cast"), "declares cast");
        check(ms.contains("closeStream"), "declares closeStream");
        check(ms.contains("coversAll"), "declares coversAll");
        check(ms.contains("defaultDiscriminator"), "declares defaultDiscriminator");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateContainedTypes"), "declares generateContainedTypes");
        check(ms.contains("generateHelper"), "declares generateHelper");
        check(ms.contains("generateHolder"), "declares generateHolder");
        check(ms.contains("helperRead"), "declares helperRead");
        check(ms.contains("helperType"), "declares helperType");
        check(ms.contains("helperWrite"), "declares helperWrite");
        check(ms.contains("init"), "declares init");
        check(ms.contains("openStream"), "declares openStream");
        check(ms.contains("read"), "declares read");
        check(ms.contains("readBoolean"), "declares readBoolean");
        check(ms.contains("readBranch"), "declares readBranch");
        check(ms.contains("readNonBoolean"), "declares readNonBoolean");
        check(ms.contains("safeName"), "declares safeName");
        check(ms.contains("type"), "declares type");
        check(ms.contains("unionLabelSize"), "declares unionLabelSize");
        check(ms.contains("vectorizeLabels"), "declares vectorizeLabels");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeBody"), "declares writeBody");
        check(ms.contains("writeBoolean"), "declares writeBoolean");
        check(ms.contains("writeBranch"), "declares writeBranch");
        check(ms.contains("writeBranchMethods"), "declares writeBranchMethods");
        check(ms.contains("writeClosing"), "declares writeClosing");
        check(ms.contains("writeHeading"), "declares writeHeading");
        check(ms.contains("writeNonBoolean"), "declares writeNonBoolean");
        check(ms.contains("writeVerifyDefault"), "declares writeVerifyDefault");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(fs.contains("typePackage"), "declares field typePackage");
        check(fs.contains("u"), "declares field u");
        check(fs.contains("unionIsEnum"), "declares field unionIsEnum");
        check(fs.contains("utype"), "declares field utype");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
