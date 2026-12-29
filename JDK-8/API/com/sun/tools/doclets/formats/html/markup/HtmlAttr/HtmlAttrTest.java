/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlAttr conformance: hierarchy and declared members via reflection.
 * @run main HtmlAttrTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlAttrTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlAttr");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlAttr"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALT"), "declares field ALT");
        check(fs.contains("BORDER"), "declares field BORDER");
        check(fs.contains("CELLPADDING"), "declares field CELLPADDING");
        check(fs.contains("CELLSPACING"), "declares field CELLSPACING");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CLEAR"), "declares field CLEAR");
        check(fs.contains("COLS"), "declares field COLS");
        check(fs.contains("CONTENT"), "declares field CONTENT");
        check(fs.contains("HREF"), "declares field HREF");
        check(fs.contains("HTTP_EQUIV"), "declares field HTTP_EQUIV");
        check(fs.contains("ID"), "declares field ID");
        check(fs.contains("LANG"), "declares field LANG");
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("ONLOAD"), "declares field ONLOAD");
        check(fs.contains("REL"), "declares field REL");
        check(fs.contains("ROWS"), "declares field ROWS");
        check(fs.contains("SCOPE"), "declares field SCOPE");
        check(fs.contains("SCROLLING"), "declares field SCROLLING");
        check(fs.contains("SRC"), "declares field SRC");
        check(fs.contains("SUMMARY"), "declares field SUMMARY");
        check(fs.contains("TARGET"), "declares field TARGET");
        check(fs.contains("TITLE"), "declares field TITLE");
        check(fs.contains("TYPE"), "declares field TYPE");
        check(fs.contains("WIDTH"), "declares field WIDTH");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
