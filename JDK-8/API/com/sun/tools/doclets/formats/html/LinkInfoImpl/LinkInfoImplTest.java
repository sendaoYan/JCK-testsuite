/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.LinkInfoImpl conformance: hierarchy and declared members via reflection.
 * @run main LinkInfoImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LinkInfoImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.LinkInfoImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.LinkInfoImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.util.links.LinkInfo"), "superclass com.sun.tools.doclets.internal.toolkit.util.links.LinkInfo");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("isLinkable"), "declares isLinkable");
        check(ms.contains("label"), "declares label");
        check(ms.contains("newContent"), "declares newContent");
        check(ms.contains("setContext"), "declares setContext");
        check(ms.contains("strong"), "declares strong");
        check(ms.contains("styleName"), "declares styleName");
        check(ms.contains("target"), "declares target");
        check(ms.contains("varargs"), "declares varargs");
        check(ms.contains("where"), "declares where");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("styleName"), "declares field styleName");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("where"), "declares field where");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind", "com.sun.javadoc.ClassDoc"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind,com.sun.javadoc.ClassDoc)");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind", "com.sun.javadoc.ExecutableMemberDoc"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind,com.sun.javadoc.ExecutableMemberDoc)");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl", "com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind", "com.sun.javadoc.Type"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl,com.sun.tools.doclets.formats.html.LinkInfoImpl$Kind,com.sun.javadoc.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
