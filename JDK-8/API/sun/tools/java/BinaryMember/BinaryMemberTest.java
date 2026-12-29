/*
 * @test
 * @summary sun.tools.java.BinaryMember conformance: hierarchy and declared members via reflection.
 * @run main BinaryMemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BinaryMemberTest {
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
        Class<?> c = load("sun.tools.java.BinaryMember");
        check(c.getName().equals("sun.tools.java.BinaryMember"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.MemberDefinition"), "superclass sun.tools.java.MemberDefinition");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttribute"), "declares addAttribute");
        check(ms.contains("deleteAttribute"), "declares deleteAttribute");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getAttribute"), "declares getAttribute");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isInlineable"), "declares isInlineable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("atts"), "declares field atts");
        check(fs.contains("isConstantCache"), "declares field isConstantCache");
        check(fs.contains("isConstantCached"), "declares field isConstantCached");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "sun.tools.java.ClassDefinition"), "declares ctor(sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.tools.java.ClassDefinition", "int", "sun.tools.java.Type", "sun.tools.java.Identifier", "sun.tools.java.BinaryAttribute"), "declares ctor(sun.tools.java.ClassDefinition,int,sun.tools.java.Type,sun.tools.java.Identifier,sun.tools.java.BinaryAttribute)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
