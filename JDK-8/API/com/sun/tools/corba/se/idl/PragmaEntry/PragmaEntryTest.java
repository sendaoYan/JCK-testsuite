/*
 * @test
 * @summary com.sun.tools.corba.se.idl.PragmaEntry conformance: hierarchy and declared members via reflection.
 * @run main PragmaEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PragmaEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.PragmaEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.PragmaEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "superclass com.sun.tools.corba.se.idl.SymtabEntry");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("data"), "declares data");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_data"), "declares field _data");
        check(fs.contains("pragmaGen"), "declares field pragmaGen");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.PragmaEntry"), "declares ctor(com.sun.tools.corba.se.idl.PragmaEntry)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.SymtabEntry"), "declares ctor(com.sun.tools.corba.se.idl.SymtabEntry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
