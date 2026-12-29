/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlTag conformance: hierarchy and declared members via reflection.
 * @run main HtmlTagTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlTagTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlTag");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlTag"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("endTagRequired"), "declares endTagRequired");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("A"), "declares field A");
        check(fs.contains("BLOCKQUOTE"), "declares field BLOCKQUOTE");
        check(fs.contains("BODY"), "declares field BODY");
        check(fs.contains("BR"), "declares field BR");
        check(fs.contains("CAPTION"), "declares field CAPTION");
        check(fs.contains("CENTER"), "declares field CENTER");
        check(fs.contains("CODE"), "declares field CODE");
        check(fs.contains("DD"), "declares field DD");
        check(fs.contains("DIR"), "declares field DIR");
        check(fs.contains("DIV"), "declares field DIV");
        check(fs.contains("DL"), "declares field DL");
        check(fs.contains("DT"), "declares field DT");
        check(fs.contains("EM"), "declares field EM");
        check(fs.contains("FONT"), "declares field FONT");
        check(fs.contains("FRAME"), "declares field FRAME");
        check(fs.contains("FRAMESET"), "declares field FRAMESET");
        check(fs.contains("H1"), "declares field H1");
        check(fs.contains("H2"), "declares field H2");
        check(fs.contains("H3"), "declares field H3");
        check(fs.contains("H4"), "declares field H4");
        check(fs.contains("H5"), "declares field H5");
        check(fs.contains("H6"), "declares field H6");
        check(fs.contains("HEAD"), "declares field HEAD");
        check(fs.contains("HR"), "declares field HR");
        check(fs.contains("HTML"), "declares field HTML");
        check(fs.contains("I"), "declares field I");
        check(fs.contains("IMG"), "declares field IMG");
        check(fs.contains("LI"), "declares field LI");
        check(fs.contains("LINK"), "declares field LINK");
        check(fs.contains("LISTING"), "declares field LISTING");
        check(fs.contains("MENU"), "declares field MENU");
        check(fs.contains("META"), "declares field META");
        check(fs.contains("NOFRAMES"), "declares field NOFRAMES");
        check(fs.contains("NOSCRIPT"), "declares field NOSCRIPT");
        check(fs.contains("OL"), "declares field OL");
        check(fs.contains("P"), "declares field P");
        check(fs.contains("PRE"), "declares field PRE");
        check(fs.contains("SCRIPT"), "declares field SCRIPT");
        check(fs.contains("SMALL"), "declares field SMALL");
        check(fs.contains("SPAN"), "declares field SPAN");
        check(fs.contains("STRONG"), "declares field STRONG");
        check(fs.contains("SUB"), "declares field SUB");
        check(fs.contains("TABLE"), "declares field TABLE");
        check(fs.contains("TBODY"), "declares field TBODY");
        check(fs.contains("TD"), "declares field TD");
        check(fs.contains("TH"), "declares field TH");
        check(fs.contains("TITLE"), "declares field TITLE");
        check(fs.contains("TR"), "declares field TR");
        check(fs.contains("TT"), "declares field TT");
        check(fs.contains("UL"), "declares field UL");
        check(fs.contains("blockType"), "declares field blockType");
        check(fs.contains("endTag"), "declares field endTag");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "com.sun.tools.doclets.formats.html.markup.HtmlTag$BlockType", "com.sun.tools.doclets.formats.html.markup.HtmlTag$EndTag"), "declares ctor(java.lang.String,int,com.sun.tools.doclets.formats.html.markup.HtmlTag$BlockType,com.sun.tools.doclets.formats.html.markup.HtmlTag$EndTag)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
