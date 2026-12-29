/*
 * @test
 * @summary com.sun.tools.doclint.HtmlTag.Attr conformance: hierarchy and declared members via reflection.
 * @run main AttrTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttrTest {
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
        Class<?> c = load("com.sun.tools.doclint.HtmlTag$Attr");
        check(c.getName().equals("com.sun.tools.doclint.HtmlTag$Attr"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABBR"), "declares field ABBR");
        check(fs.contains("ALIGN"), "declares field ALIGN");
        check(fs.contains("ALT"), "declares field ALT");
        check(fs.contains("AXIS"), "declares field AXIS");
        check(fs.contains("BGCOLOR"), "declares field BGCOLOR");
        check(fs.contains("BORDER"), "declares field BORDER");
        check(fs.contains("CELLPADDING"), "declares field CELLPADDING");
        check(fs.contains("CELLSPACING"), "declares field CELLSPACING");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("CHAROFF"), "declares field CHAROFF");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CLEAR"), "declares field CLEAR");
        check(fs.contains("COLOR"), "declares field COLOR");
        check(fs.contains("COLSPAN"), "declares field COLSPAN");
        check(fs.contains("COMPACT"), "declares field COMPACT");
        check(fs.contains("FACE"), "declares field FACE");
        check(fs.contains("FRAME"), "declares field FRAME");
        check(fs.contains("HEADERS"), "declares field HEADERS");
        check(fs.contains("HEIGHT"), "declares field HEIGHT");
        check(fs.contains("HREF"), "declares field HREF");
        check(fs.contains("HSPACE"), "declares field HSPACE");
        check(fs.contains("ID"), "declares field ID");
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("NOWRAP"), "declares field NOWRAP");
        check(fs.contains("REVERSED"), "declares field REVERSED");
        check(fs.contains("ROWSPAN"), "declares field ROWSPAN");
        check(fs.contains("RULES"), "declares field RULES");
        check(fs.contains("SCOPE"), "declares field SCOPE");
        check(fs.contains("SIZE"), "declares field SIZE");
        check(fs.contains("SPACE"), "declares field SPACE");
        check(fs.contains("SRC"), "declares field SRC");
        check(fs.contains("START"), "declares field START");
        check(fs.contains("STYLE"), "declares field STYLE");
        check(fs.contains("SUMMARY"), "declares field SUMMARY");
        check(fs.contains("TARGET"), "declares field TARGET");
        check(fs.contains("TYPE"), "declares field TYPE");
        check(fs.contains("VALIGN"), "declares field VALIGN");
        check(fs.contains("VALUE"), "declares field VALUE");
        check(fs.contains("VSPACE"), "declares field VSPACE");
        check(fs.contains("WIDTH"), "declares field WIDTH");
        check(fs.contains("index"), "declares field index");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
