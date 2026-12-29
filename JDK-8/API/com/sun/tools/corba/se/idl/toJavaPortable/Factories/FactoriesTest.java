/*
 * @test
 * @summary com.sun.tools.corba.se.idl.toJavaPortable.Factories conformance: hierarchy and declared members via reflection.
 * @run main FactoriesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FactoriesTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.toJavaPortable.Factories");
        check(c.getName().equals("com.sun.tools.corba.se.idl.toJavaPortable.Factories"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.Factories"), "superclass com.sun.tools.corba.se.idl.Factories");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arguments"), "declares arguments");
        check(ms.contains("defaultFactory"), "declares defaultFactory");
        check(ms.contains("genFactory"), "declares genFactory");
        check(ms.contains("helper"), "declares helper");
        check(ms.contains("holder"), "declares holder");
        check(ms.contains("languageKeywords"), "declares languageKeywords");
        check(ms.contains("skeleton"), "declares skeleton");
        check(ms.contains("stub"), "declares stub");
        check(ms.contains("valueFactory"), "declares valueFactory");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_defaultFactory"), "declares field _defaultFactory");
        check(fs.contains("_helper"), "declares field _helper");
        check(fs.contains("_holder"), "declares field _holder");
        check(fs.contains("_skeleton"), "declares field _skeleton");
        check(fs.contains("_stub"), "declares field _stub");
        check(fs.contains("_valueFactory"), "declares field _valueFactory");
        check(fs.contains("keywords"), "declares field keywords");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
