/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass conformance: hierarchy and declared members via reflection.
 * @run main BIClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BIClassTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getExistingClassRef"), "declares getExistingClassRef");
        check(ms.contains("getJavadoc"), "declares getJavadoc");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getRecursive"), "declares getRecursive");
        check(ms.contains("getUserSpecifiedImplClass"), "declares getUserSpecifiedImplClass");
        check(ms.contains("setParent"), "declares setParent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("className"), "declares field className");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("recursive"), "declares field recursive");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("userSpecifiedImplClass"), "declares field userSpecifiedImplClass");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
