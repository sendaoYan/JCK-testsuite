/*
 * @test
 * @summary com.sun.tools.corba.se.idl.constExpr.Terminal conformance: hierarchy and declared members via reflection.
 * @run main TerminalTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TerminalTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.constExpr.Terminal");
        check(c.getName().equals("com.sun.tools.corba.se.idl.constExpr.Terminal"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.constExpr.Expression"), "superclass com.sun.tools.corba.se.idl.constExpr.Expression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("evaluate"), "declares evaluate");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.ConstEntry"), "declares ctor(com.sun.tools.corba.se.idl.ConstEntry)");
        check(hasCtor(c, "java.lang.String", "boolean"), "declares ctor(java.lang.String,boolean)");
        check(hasCtor(c, "java.lang.String", "java.lang.Boolean"), "declares ctor(java.lang.String,java.lang.Boolean)");
        check(hasCtor(c, "java.lang.String", "java.lang.Character", "boolean"), "declares ctor(java.lang.String,java.lang.Character,boolean)");
        check(hasCtor(c, "java.lang.String", "java.lang.Double"), "declares ctor(java.lang.String,java.lang.Double)");
        check(hasCtor(c, "java.lang.String", "java.lang.Long"), "declares ctor(java.lang.String,java.lang.Long)");
        check(hasCtor(c, "java.lang.String", "java.math.BigInteger"), "declares ctor(java.lang.String,java.math.BigInteger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
