/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.ProfileWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main ProfileWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProfileWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.ProfileWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.ProfileWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.HtmlDocletWriter"), "superclass com.sun.tools.doclets.formats.html.HtmlDocletWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.ProfileSummaryWriter"), "implements com.sun.tools.doclets.internal.toolkit.ProfileSummaryWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassesSummary"), "declares addClassesSummary");
        check(ms.contains("addPackageDeprecationInfo"), "declares addPackageDeprecationInfo");
        check(ms.contains("addProfileFooter"), "declares addProfileFooter");
        check(ms.contains("getContentHeader"), "declares getContentHeader");
        check(ms.contains("getNavLinkNext"), "declares getNavLinkNext");
        check(ms.contains("getNavLinkPrevious"), "declares getNavLinkPrevious");
        check(ms.contains("getPackageSummaryHeader"), "declares getPackageSummaryHeader");
        check(ms.contains("getPackageSummaryTree"), "declares getPackageSummaryTree");
        check(ms.contains("getProfileHeader"), "declares getProfileHeader");
        check(ms.contains("getSummaryHeader"), "declares getSummaryHeader");
        check(ms.contains("getSummaryTree"), "declares getSummaryTree");
        check(ms.contains("printDocument"), "declares printDocument");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("nextProfile"), "declares field nextProfile");
        check(fs.contains("prevProfile"), "declares field prevProfile");
        check(fs.contains("profile"), "declares field profile");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.javac.jvm.Profile", "com.sun.tools.javac.jvm.Profile", "com.sun.tools.javac.jvm.Profile"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.javac.jvm.Profile,com.sun.tools.javac.jvm.Profile,com.sun.tools.javac.jvm.Profile)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
