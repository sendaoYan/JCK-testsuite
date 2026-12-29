/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.Helper conformance: hierarchy and declared members via reflection.
 * @run main HelperTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HelperTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.Helper");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.Helper"), "binary name");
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
        check(ms.contains("closeStream"), "declares closeStream");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("init"), "declares init");
        check(ms.contains("openStream"), "declares openStream");
        check(ms.contains("stubName"), "declares stubName");
        check(ms.contains("writeBody"), "declares writeBody");
        check(ms.contains("writeClosing"), "declares writeClosing");
        check(ms.contains("writeCtors"), "declares writeCtors");
        check(ms.contains("writeExtract"), "declares writeExtract");
        check(ms.contains("writeGetClass"), "declares writeGetClass");
        check(ms.contains("writeGetID"), "declares writeGetID");
        check(ms.contains("writeGetInstance"), "declares writeGetInstance");
        check(ms.contains("writeGetSafeBaseIds"), "declares writeGetSafeBaseIds");
        check(ms.contains("writeGetType"), "declares writeGetType");
        check(ms.contains("writeHeading"), "declares writeHeading");
        check(ms.contains("writeHelperInterface"), "declares writeHelperInterface");
        check(ms.contains("writeID"), "declares writeID");
        check(ms.contains("writeInsert"), "declares writeInsert");
        check(ms.contains("writeInstVars"), "declares writeInstVars");
        check(ms.contains("writeNarrow"), "declares writeNarrow");
        check(ms.contains("writeRead"), "declares writeRead");
        check(ms.contains("writeRemoteNarrow"), "declares writeRemoteNarrow");
        check(ms.contains("writeRemoteNarrowForAbstract"), "declares writeRemoteNarrowForAbstract");
        check(ms.contains("writeRemoteNarrowForLocal"), "declares writeRemoteNarrowForLocal");
        check(ms.contains("writeRemoteUncheckedNarrowForAbstract"), "declares writeRemoteUncheckedNarrowForAbstract");
        check(ms.contains("writeRemoteUncheckedNarrowForLocal"), "declares writeRemoteUncheckedNarrowForLocal");
        check(ms.contains("writeType"), "declares writeType");
        check(ms.contains("writeUncheckedNarrow"), "declares writeUncheckedNarrow");
        check(ms.contains("writeUncheckedRemoteNarrow"), "declares writeUncheckedRemoteNarrow");
        check(ms.contains("writeValueHelperInterface"), "declares writeValueHelperInterface");
        check(ms.contains("writeWrite"), "declares writeWrite");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("entry"), "declares field entry");
        check(fs.contains("helperClass"), "declares field helperClass");
        check(fs.contains("helperType"), "declares field helperType");
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("symbolTable"), "declares field symbolTable");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
