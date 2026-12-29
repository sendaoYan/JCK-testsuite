/*
 * @test
 * @summary com.sun.java.swing.action.AlignCenterAction conformance: hierarchy and declared members via reflection.
 * @run main AlignCenterActionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AlignCenterActionTest {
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
        Class<?> c = load("com.sun.java.swing.action.AlignCenterAction");
        check(c.getName().equals("com.sun.java.swing.action.AlignCenterAction"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.java.swing.action.StateChangeAction"), "superclass com.sun.java.swing.action.StateChangeAction");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("VALUE_ACCELERATOR"), "declares field VALUE_ACCELERATOR");
        check(fs.contains("VALUE_COMMAND"), "declares field VALUE_COMMAND");
        check(fs.contains("VALUE_LARGE_ICON"), "declares field VALUE_LARGE_ICON");
        check(fs.contains("VALUE_LONG_DESCRIPTION"), "declares field VALUE_LONG_DESCRIPTION");
        check(fs.contains("VALUE_MNEMONIC"), "declares field VALUE_MNEMONIC");
        check(fs.contains("VALUE_NAME"), "declares field VALUE_NAME");
        check(fs.contains("VALUE_SHORT_DESCRIPTION"), "declares field VALUE_SHORT_DESCRIPTION");
        check(fs.contains("VALUE_SMALL_ICON"), "declares field VALUE_SMALL_ICON");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
