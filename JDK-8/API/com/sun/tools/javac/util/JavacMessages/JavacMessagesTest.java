/*
 * @test
 * @summary com.sun.tools.javac.util.JavacMessages conformance: hierarchy and declared members via reflection.
 * @run main JavacMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacMessagesTest {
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
        Class<?> c = load("com.sun.tools.javac.util.JavacMessages");
        check(c.getName().equals("com.sun.tools.javac.util.JavacMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.api.Messages"), "implements com.sun.tools.javac.api.Messages");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("getBundles"), "declares getBundles");
        check(ms.contains("getCurrentLocale"), "declares getCurrentLocale");
        check(ms.contains("getDefaultBundle"), "declares getDefaultBundle");
        check(ms.contains("getDefaultLocalizedString"), "declares getDefaultLocalizedString");
        check(ms.contains("getDefaultMessages"), "declares getDefaultMessages");
        check(ms.contains("getLocalizedString"), "declares getLocalizedString");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("setCurrentLocale"), "declares setCurrentLocale");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bundleCache"), "declares field bundleCache");
        check(fs.contains("bundleNames"), "declares field bundleNames");
        check(fs.contains("currentBundles"), "declares field currentBundles");
        check(fs.contains("currentLocale"), "declares field currentLocale");
        check(fs.contains("defaultBundle"), "declares field defaultBundle");
        check(fs.contains("defaultBundleName"), "declares field defaultBundleName");
        check(fs.contains("defaultMessages"), "declares field defaultMessages");
        check(fs.contains("messagesKey"), "declares field messagesKey");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.util.Locale"), "declares ctor(java.lang.String,java.util.Locale)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
