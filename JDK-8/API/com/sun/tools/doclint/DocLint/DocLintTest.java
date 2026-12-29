/*
 * @test
 * @summary com.sun.tools.doclint.DocLint conformance: hierarchy and declared members via reflection.
 * @run main DocLintTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocLintTest {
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
        Class<?> c = load("com.sun.tools.doclint.DocLint");
        check(c.getName().equals("com.sun.tools.doclint.DocLint"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.source.util.Plugin"), "implements com.sun.source.util.Plugin");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isValidOption"), "declares isValidOption");
        check(ms.contains("localize"), "declares localize");
        check(ms.contains("main"), "declares main");
        check(ms.contains("processArgs"), "declares processArgs");
        check(ms.contains("reportStats"), "declares reportStats");
        check(ms.contains("run"), "declares run");
        check(ms.contains("scan"), "declares scan");
        check(ms.contains("showHelp"), "declares showHelp");
        check(ms.contains("splitPath"), "declares splitPath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("STATS"), "declares field STATS");
        check(fs.contains("TAGS_SEPARATOR"), "declares field TAGS_SEPARATOR");
        check(fs.contains("XCUSTOM_TAGS_PREFIX"), "declares field XCUSTOM_TAGS_PREFIX");
        check(fs.contains("XIMPLICIT_HEADERS"), "declares field XIMPLICIT_HEADERS");
        check(fs.contains("XMSGS_CUSTOM_PREFIX"), "declares field XMSGS_CUSTOM_PREFIX");
        check(fs.contains("XMSGS_OPTION"), "declares field XMSGS_OPTION");
        check(fs.contains("checker"), "declares field checker");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("javacBootClassPath"), "declares field javacBootClassPath");
        check(fs.contains("javacClassPath"), "declares field javacClassPath");
        check(fs.contains("javacFiles"), "declares field javacFiles");
        check(fs.contains("javacOpts"), "declares field javacOpts");
        check(fs.contains("javacSourcePath"), "declares field javacSourcePath");
        check(fs.contains("needHelp"), "declares field needHelp");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
