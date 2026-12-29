/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.markup.HtmlTree conformance: hierarchy and declared members via reflection.
 * @run main HtmlTreeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HtmlTreeTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.markup.HtmlTree");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.markup.HtmlTree"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.internal.toolkit.Content"), "superclass com.sun.tools.doclets.internal.toolkit.Content");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("A"), "declares A");
        check(ms.contains("A_NAME"), "declares A_NAME");
        check(ms.contains("CAPTION"), "declares CAPTION");
        check(ms.contains("CODE"), "declares CODE");
        check(ms.contains("DD"), "declares DD");
        check(ms.contains("DIV"), "declares DIV");
        check(ms.contains("DL"), "declares DL");
        check(ms.contains("DT"), "declares DT");
        check(ms.contains("FRAME"), "declares FRAME");
        check(ms.contains("FRAMESET"), "declares FRAMESET");
        check(ms.contains("HEADING"), "declares HEADING");
        check(ms.contains("HTML"), "declares HTML");
        check(ms.contains("LI"), "declares LI");
        check(ms.contains("LINK"), "declares LINK");
        check(ms.contains("META"), "declares META");
        check(ms.contains("NOSCRIPT"), "declares NOSCRIPT");
        check(ms.contains("P"), "declares P");
        check(ms.contains("SCRIPT"), "declares SCRIPT");
        check(ms.contains("SMALL"), "declares SMALL");
        check(ms.contains("SPAN"), "declares SPAN");
        check(ms.contains("TABLE"), "declares TABLE");
        check(ms.contains("TD"), "declares TD");
        check(ms.contains("TH"), "declares TH");
        check(ms.contains("TITLE"), "declares TITLE");
        check(ms.contains("TR"), "declares TR");
        check(ms.contains("UL"), "declares UL");
        check(ms.contains("addAttr"), "declares addAttr");
        check(ms.contains("addContent"), "declares addContent");
        check(ms.contains("addStyle"), "declares addStyle");
        check(ms.contains("charCount"), "declares charCount");
        check(ms.contains("encodeURL"), "declares encodeURL");
        check(ms.contains("escapeHtmlChars"), "declares escapeHtmlChars");
        check(ms.contains("hasAttr"), "declares hasAttr");
        check(ms.contains("hasAttrs"), "declares hasAttrs");
        check(ms.contains("hasContent"), "declares hasContent");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("isInline"), "declares isInline");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("setTitle"), "declares setTitle");
        check(ms.contains("stripHtml"), "declares stripHtml");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY"), "declares field EMPTY");
        check(fs.contains("NONENCODING_CHARS"), "declares field NONENCODING_CHARS");
        check(fs.contains("attrs"), "declares field attrs");
        check(fs.contains("content"), "declares field content");
        check(fs.contains("htmlTag"), "declares field htmlTag");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.markup.HtmlTag"), "declares ctor(com.sun.tools.doclets.formats.html.markup.HtmlTag)");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.markup.HtmlTag", "[Lcom.sun.tools.doclets.internal.toolkit.Content;"), "declares ctor(com.sun.tools.doclets.formats.html.markup.HtmlTag,[Lcom.sun.tools.doclets.internal.toolkit.Content;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
