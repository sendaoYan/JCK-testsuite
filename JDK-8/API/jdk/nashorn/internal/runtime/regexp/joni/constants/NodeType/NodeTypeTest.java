/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.NodeType conformance: hierarchy and declared members via reflection.
 * @run main NodeTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeType");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeType"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLOWED_IN_LB"), "declares field ALLOWED_IN_LB");
        check(fs.contains("ALT"), "declares field ALT");
        check(fs.contains("ANCHOR"), "declares field ANCHOR");
        check(fs.contains("BIT_ALT"), "declares field BIT_ALT");
        check(fs.contains("BIT_ANCHOR"), "declares field BIT_ANCHOR");
        check(fs.contains("BIT_BREF"), "declares field BIT_BREF");
        check(fs.contains("BIT_CALL"), "declares field BIT_CALL");
        check(fs.contains("BIT_CANY"), "declares field BIT_CANY");
        check(fs.contains("BIT_CCLASS"), "declares field BIT_CCLASS");
        check(fs.contains("BIT_CTYPE"), "declares field BIT_CTYPE");
        check(fs.contains("BIT_ENCLOSE"), "declares field BIT_ENCLOSE");
        check(fs.contains("BIT_LIST"), "declares field BIT_LIST");
        check(fs.contains("BIT_QTFR"), "declares field BIT_QTFR");
        check(fs.contains("BIT_STR"), "declares field BIT_STR");
        check(fs.contains("BREF"), "declares field BREF");
        check(fs.contains("CALL"), "declares field CALL");
        check(fs.contains("CANY"), "declares field CANY");
        check(fs.contains("CCLASS"), "declares field CCLASS");
        check(fs.contains("CTYPE"), "declares field CTYPE");
        check(fs.contains("ENCLOSE"), "declares field ENCLOSE");
        check(fs.contains("LIST"), "declares field LIST");
        check(fs.contains("QTFR"), "declares field QTFR");
        check(fs.contains("SIMPLE"), "declares field SIMPLE");
        check(fs.contains("STR"), "declares field STR");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
