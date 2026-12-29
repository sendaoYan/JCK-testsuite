/*
 * @test
 * @summary com.sun.tools.javap.Options conformance: hierarchy and declared members via reflection.
 * @run main OptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionsTest {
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
        Class<?> c = load("com.sun.tools.javap.Options");
        check(c.getName().equals("com.sun.tools.javap.Options"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkAccess"), "declares checkAccess");
        check(ms.contains("instance"), "declares instance");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessOptions"), "declares field accessOptions");
        check(fs.contains("details"), "declares field details");
        check(fs.contains("fullVersion"), "declares field fullVersion");
        check(fs.contains("help"), "declares field help");
        check(fs.contains("indentWidth"), "declares field indentWidth");
        check(fs.contains("showAccess"), "declares field showAccess");
        check(fs.contains("showAllAttrs"), "declares field showAllAttrs");
        check(fs.contains("showConstants"), "declares field showConstants");
        check(fs.contains("showDescriptors"), "declares field showDescriptors");
        check(fs.contains("showDisassembled"), "declares field showDisassembled");
        check(fs.contains("showFlags"), "declares field showFlags");
        check(fs.contains("showInnerClasses"), "declares field showInnerClasses");
        check(fs.contains("showLineAndLocalVariableTables"), "declares field showLineAndLocalVariableTables");
        check(fs.contains("sysInfo"), "declares field sysInfo");
        check(fs.contains("tabColumn"), "declares field tabColumn");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("version"), "declares field version");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
