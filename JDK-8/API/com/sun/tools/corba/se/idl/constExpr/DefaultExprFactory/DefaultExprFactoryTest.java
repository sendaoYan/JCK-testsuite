/*
 * @test
 * @summary com.sun.tools.corba.se.idl.constExpr.DefaultExprFactory conformance: hierarchy and declared members via reflection.
 * @run main DefaultExprFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DefaultExprFactoryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.constExpr.DefaultExprFactory");
        check(c.getName().equals("com.sun.tools.corba.se.idl.constExpr.DefaultExprFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.corba.se.idl.constExpr.ExprFactory"), "implements com.sun.tools.corba.se.idl.constExpr.ExprFactory");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("and"), "declares and");
        check(ms.contains("booleanAnd"), "declares booleanAnd");
        check(ms.contains("booleanNot"), "declares booleanNot");
        check(ms.contains("booleanOr"), "declares booleanOr");
        check(ms.contains("divide"), "declares divide");
        check(ms.contains("equal"), "declares equal");
        check(ms.contains("greaterEqual"), "declares greaterEqual");
        check(ms.contains("greaterThan"), "declares greaterThan");
        check(ms.contains("lessEqual"), "declares lessEqual");
        check(ms.contains("lessThan"), "declares lessThan");
        check(ms.contains("minus"), "declares minus");
        check(ms.contains("modulo"), "declares modulo");
        check(ms.contains("negative"), "declares negative");
        check(ms.contains("not"), "declares not");
        check(ms.contains("notEqual"), "declares notEqual");
        check(ms.contains("or"), "declares or");
        check(ms.contains("plus"), "declares plus");
        check(ms.contains("positive"), "declares positive");
        check(ms.contains("shiftLeft"), "declares shiftLeft");
        check(ms.contains("shiftRight"), "declares shiftRight");
        check(ms.contains("terminal"), "declares terminal");
        check(ms.contains("times"), "declares times");
        check(ms.contains("xor"), "declares xor");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
