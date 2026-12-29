/*
 * @test
 * @summary sun.tools.jstat.ColumnFormat conformance: hierarchy and declared members via reflection.
 * @run main ColumnFormatTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ColumnFormatTest {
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
        Class<?> c = load("sun.tools.jstat.ColumnFormat");
        check(c.getName().equals("sun.tools.jstat.ColumnFormat"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.jstat.OptionFormat"), "superclass sun.tools.jstat.OptionFormat");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAlignment"), "declares getAlignment");
        check(ms.contains("getExpression"), "declares getExpression");
        check(ms.contains("getFormat"), "declares getFormat");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getPreviousValue"), "declares getPreviousValue");
        check(ms.contains("getScale"), "declares getScale");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getWidth"), "declares getWidth");
        check(ms.contains("printFormat"), "declares printFormat");
        check(ms.contains("setAlignment"), "declares setAlignment");
        check(ms.contains("setExpression"), "declares setExpression");
        check(ms.contains("setFormat"), "declares setFormat");
        check(ms.contains("setHeader"), "declares setHeader");
        check(ms.contains("setPreviousValue"), "declares setPreviousValue");
        check(ms.contains("setScale"), "declares setScale");
        check(ms.contains("setWidth"), "declares setWidth");
        check(ms.contains("validate"), "declares validate");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("align"), "declares field align");
        check(fs.contains("expression"), "declares field expression");
        check(fs.contains("format"), "declares field format");
        check(fs.contains("header"), "declares field header");
        check(fs.contains("number"), "declares field number");
        check(fs.contains("previousValue"), "declares field previousValue");
        check(fs.contains("scale"), "declares field scale");
        check(fs.contains("width"), "declares field width");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
