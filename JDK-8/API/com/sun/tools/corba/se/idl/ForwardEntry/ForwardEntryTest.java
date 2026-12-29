/*
 * @test
 * @summary com.sun.tools.corba.se.idl.ForwardEntry conformance: hierarchy and declared members via reflection.
 * @run main ForwardEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ForwardEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.ForwardEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.ForwardEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "superclass com.sun.tools.corba.se.idl.SymtabEntry");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.InterfaceType"), "implements com.sun.tools.corba.se.idl.InterfaceType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("getInterfaceType"), "declares getInterfaceType");
        check(ms.contains("replaceForwardDecl"), "declares replaceForwardDecl");
        check(ms.contains("setInterfaceType"), "declares setInterfaceType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_type"), "declares field _type");
        check(fs.contains("derivers"), "declares field derivers");
        check(fs.contains("forwardGen"), "declares field forwardGen");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.ForwardEntry"), "declares ctor(com.sun.tools.corba.se.idl.ForwardEntry)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry,com.sun.tools.corba.se.idl.IDLID)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
