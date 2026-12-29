/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.DocFile conformance: hierarchy and declared members via reflection.
 * @run main DocFileTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocFileTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.DocFile");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.DocFile"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canRead"), "declares canRead");
        check(ms.contains("canWrite"), "declares canWrite");
        check(ms.contains("copyFile"), "declares copyFile");
        check(ms.contains("copyResource"), "declares copyResource");
        check(ms.contains("createFileForDirectory"), "declares createFileForDirectory");
        check(ms.contains("createFileForInput"), "declares createFileForInput");
        check(ms.contains("createFileForOutput"), "declares createFileForOutput");
        check(ms.contains("exists"), "declares exists");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("isAbsolute"), "declares isAbsolute");
        check(ms.contains("isDirectory"), "declares isDirectory");
        check(ms.contains("isFile"), "declares isFile");
        check(ms.contains("isSameFile"), "declares isSameFile");
        check(ms.contains("list"), "declares list");
        check(ms.contains("mkdirs"), "declares mkdirs");
        check(ms.contains("openInputStream"), "declares openInputStream");
        check(ms.contains("openOutputStream"), "declares openOutputStream");
        check(ms.contains("openWriter"), "declares openWriter");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolveAgainst"), "declares resolveAgainst");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("path"), "declares field path");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration)");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration", "javax.tools.JavaFileManager$Location", "com.sun.tools.doclets.internal.toolkit.util.DocPath"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration,javax.tools.JavaFileManager$Location,com.sun.tools.doclets.internal.toolkit.util.DocPath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
