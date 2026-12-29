/*
 * @test
 * @summary com.sun.xml.internal.xsom.parser.XSOMParser conformance: hierarchy and declared members via reflection.
 * @run main XSOMParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class XSOMParserTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.parser.XSOMParser");
        check(c.getName().equals("com.sun.xml.internal.xsom.parser.XSOMParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnnotationParserFactory"), "declares getAnnotationParserFactory");
        check(ms.contains("getDocuments"), "declares getDocuments");
        check(ms.contains("getEntityResolver"), "declares getEntityResolver");
        check(ms.contains("getErrorHandler"), "declares getErrorHandler");
        check(ms.contains("getParserHandler"), "declares getParserHandler");
        check(ms.contains("getResult"), "declares getResult");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("setAnnotationParser"), "declares setAnnotationParser");
        check(ms.contains("setEntityResolver"), "declares setEntityResolver");
        check(ms.contains("setErrorHandler"), "declares setErrorHandler");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("apFactory"), "declares field apFactory");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("entityResolver"), "declares field entityResolver");
        check(fs.contains("userErrorHandler"), "declares field userErrorHandler");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.xml.internal.xsom.parser.XMLParser"), "declares ctor(com.sun.xml.internal.xsom.parser.XMLParser)");
        check(hasCtor(c, "javax.xml.parsers.SAXParserFactory"), "declares ctor(javax.xml.parsers.SAXParserFactory)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
