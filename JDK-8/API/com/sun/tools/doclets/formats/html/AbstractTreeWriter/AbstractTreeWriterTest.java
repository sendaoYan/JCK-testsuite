/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.AbstractTreeWriter conformance: hierarchy and declared members via reflection.
 * @run main AbstractTreeWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractTreeWriterTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.AbstractTreeWriter");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.AbstractTreeWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.HtmlDocletWriter"), "superclass com.sun.tools.doclets.formats.html.HtmlDocletWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExtendsImplements"), "declares addExtendsImplements");
        check(ms.contains("addLevelInfo"), "declares addLevelInfo");
        check(ms.contains("addPartialInfo"), "declares addPartialInfo");
        check(ms.contains("addTree"), "declares addTree");
        check(ms.contains("getNavLinkTree"), "declares getNavLinkTree");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LI_CIRCLE"), "declares field LI_CIRCLE");
        check(fs.contains("classtree"), "declares field classtree");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.internal.toolkit.util.DocPath", "com.sun.tools.doclets.internal.toolkit.util.ClassTree"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.internal.toolkit.util.DocPath,com.sun.tools.doclets.internal.toolkit.util.ClassTree)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
