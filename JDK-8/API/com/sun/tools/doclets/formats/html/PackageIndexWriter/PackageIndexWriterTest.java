/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.PackageIndexWriter conformance: hierarchy and declared members via reflection.
 * @run main PackageIndexWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PackageIndexWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.PackageIndexWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.PackageIndexWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.AbstractPackageIndexWriter"), "superclass com.sun.tools.doclets.formats.html.AbstractPackageIndexWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addIndex"), "declares addIndex");
        check(ms.contains("addNavigationBarFooter"), "declares addNavigationBarFooter");
        check(ms.contains("addNavigationBarHeader"), "declares addNavigationBarHeader");
        check(ms.contains("addOverview"), "declares addOverview");
        check(ms.contains("addOverviewComment"), "declares addOverviewComment");
        check(ms.contains("addOverviewHeader"), "declares addOverviewHeader");
        check(ms.contains("addPackagesList"), "declares addPackagesList");
        check(ms.contains("addProfilesList"), "declares addProfilesList");
        check(ms.contains("generate"), "declares generate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("groupList"), "declares field groupList");
        check(fs.contains("groupPackageMap"), "declares field groupPackageMap");
        check(fs.contains("root"), "declares field root");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
