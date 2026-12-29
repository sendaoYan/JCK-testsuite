/*
 * @test
 * @summary com.sun.tools.javac.comp.Annotate conformance: hierarchy and declared members via reflection.
 * @run main AnnotateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AnnotateTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.Annotate");
        check(c.getName().equals("com.sun.tools.javac.comp.Annotate"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("afterRepeated"), "declares afterRepeated");
        check(ms.contains("earlier"), "declares earlier");
        check(ms.contains("enterAnnotation"), "declares enterAnnotation");
        check(ms.contains("enterAttributeValue"), "declares enterAttributeValue");
        check(ms.contains("enterDone"), "declares enterDone");
        check(ms.contains("enterDoneWithoutFlush"), "declares enterDoneWithoutFlush");
        check(ms.contains("enterStart"), "declares enterStart");
        check(ms.contains("enterTypeAnnotation"), "declares enterTypeAnnotation");
        check(ms.contains("extractContainingType"), "declares extractContainingType");
        check(ms.contains("filterSame"), "declares filterSame");
        check(ms.contains("flush"), "declares flush");
        check(ms.contains("getContainingType"), "declares getContainingType");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("normal"), "declares normal");
        check(ms.contains("processRepeatedAnnotations"), "declares processRepeatedAnnotations");
        check(ms.contains("repeated"), "declares repeated");
        check(ms.contains("typeAnnotation"), "declares typeAnnotation");
        check(ms.contains("validate"), "declares validate");
        check(ms.contains("validateContainer"), "declares validateContainer");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("afterRepeatedQ"), "declares field afterRepeatedQ");
        check(fs.contains("annotateKey"), "declares field annotateKey");
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("cfolder"), "declares field cfolder");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("enterCount"), "declares field enterCount");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("q"), "declares field q");
        check(fs.contains("repeatedQ"), "declares field repeatedQ");
        check(fs.contains("rs"), "declares field rs");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("typesQ"), "declares field typesQ");
        check(fs.contains("validateQ"), "declares field validateQ");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
