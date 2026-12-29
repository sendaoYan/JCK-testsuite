/*
 * @test
 * @summary com.sun.tools.corba.se.idl.UnionEntry conformance: hierarchy and declared members via reflection.
 * @run main UnionEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnionEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.UnionEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.UnionEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "superclass com.sun.tools.corba.se.idl.SymtabEntry");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBranch"), "declares addBranch");
        check(ms.contains("addContained"), "declares addContained");
        check(ms.contains("branches"), "declares branches");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("contained"), "declares contained");
        check(ms.contains("defaultBranch"), "declares defaultBranch");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("has"), "declares has");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_branches"), "declares field _branches");
        check(fs.contains("_contained"), "declares field _contained");
        check(fs.contains("_defaultBranch"), "declares field _defaultBranch");
        check(fs.contains("unionGen"), "declares field unionGen");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry,com.sun.tools.corba.se.idl.IDLID)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.UnionEntry"), "declares ctor(com.sun.tools.corba.se.idl.UnionEntry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
