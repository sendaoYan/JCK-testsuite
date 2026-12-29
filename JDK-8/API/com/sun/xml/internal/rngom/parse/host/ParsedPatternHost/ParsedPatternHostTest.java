/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.host.ParsedPatternHost conformance: hierarchy and declared members via reflection.
 * @run main ParsedPatternHostTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParsedPatternHostTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.host.ParsedPatternHost");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.host.ParsedPatternHost"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.ast.om.ParsedPattern"), "implements com.sun.xml.internal.rngom.ast.om.ParsedPattern");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("lhs"), "declares field lhs");
        check(fs.contains("rhs"), "declares field rhs");
        check(hasCtor(c, "com.sun.xml.internal.rngom.ast.om.ParsedPattern", "com.sun.xml.internal.rngom.ast.om.ParsedPattern"), "declares ctor(com.sun.xml.internal.rngom.ast.om.ParsedPattern,com.sun.xml.internal.rngom.ast.om.ParsedPattern)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
