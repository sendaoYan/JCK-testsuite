/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.scd.SCDParserConstants conformance: hierarchy and declared members via reflection.
 * @run main SCDParserConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SCDParserConstantsTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.scd.SCDParserConstants");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.scd.SCDParserConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BaseChar"), "declares field BaseChar");
        check(fs.contains("CombiningChar"), "declares field CombiningChar");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("Extender"), "declares field Extender");
        check(fs.contains("FACETNAME"), "declares field FACETNAME");
        check(fs.contains("Ideographic"), "declares field Ideographic");
        check(fs.contains("Letter"), "declares field Letter");
        check(fs.contains("NCNAME"), "declares field NCNAME");
        check(fs.contains("NUMBER"), "declares field NUMBER");
        check(fs.contains("UnicodeDigit"), "declares field UnicodeDigit");
        check(fs.contains("tokenImage"), "declares field tokenImage");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
