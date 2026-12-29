/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ECMAErrors conformance: hierarchy and declared members via reflection.
 * @run main ECMAErrorsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ECMAErrorsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ECMAErrors");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ECMAErrors"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asEcmaException"), "declares asEcmaException");
        check(ms.contains("error"), "declares error");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("isScriptFrame"), "declares isScriptFrame");
        check(ms.contains("rangeError"), "declares rangeError");
        check(ms.contains("referenceError"), "declares referenceError");
        check(ms.contains("syntaxError"), "declares syntaxError");
        check(ms.contains("typeError"), "declares typeError");
        check(ms.contains("uriError"), "declares uriError");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MESSAGES_BUNDLE"), "declares field MESSAGES_BUNDLE");
        check(fs.contains("MESSAGES_RESOURCE"), "declares field MESSAGES_RESOURCE");
        check(fs.contains("scriptPackage"), "declares field scriptPackage");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
