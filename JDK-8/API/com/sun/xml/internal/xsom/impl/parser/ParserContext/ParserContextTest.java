/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.ParserContext conformance: hierarchy and declared members via reflection.
 * @run main ParserContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParserContextTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.ParserContext");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.ParserContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnnotationParserFactory"), "declares getAnnotationParserFactory");
        check(ms.contains("getEntityResolver"), "declares getEntityResolver");
        check(ms.contains("getResult"), "declares getResult");
        check(ms.contains("newNGCCRuntime"), "declares newNGCCRuntime");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("setErrorFlag"), "declares setErrorFlag");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errorCheckers"), "declares field errorCheckers");
        check(fs.contains("errorHandler"), "declares field errorHandler");
        check(fs.contains("hadError"), "declares field hadError");
        check(fs.contains("noopHandler"), "declares field noopHandler");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("parsedDocuments"), "declares field parsedDocuments");
        check(fs.contains("parser"), "declares field parser");
        check(fs.contains("patcherManager"), "declares field patcherManager");
        check(fs.contains("patchers"), "declares field patchers");
        check(fs.contains("schemaSet"), "declares field schemaSet");
        check(hasCtor(c, "com.sun.xml.internal.xsom.parser.XSOMParser", "com.sun.xml.internal.xsom.parser.XMLParser"), "declares ctor(com.sun.xml.internal.xsom.parser.XSOMParser,com.sun.xml.internal.xsom.parser.XMLParser)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
