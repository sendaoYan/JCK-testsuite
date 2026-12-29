/*
 * @test
 * @summary com.sun.codemodel.internal.JExpressionImpl conformance: hierarchy and declared members via reflection.
 * @run main JExpressionImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JExpressionImplTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JExpressionImpl");
        check(c.getName().equals("com.sun.codemodel.internal.JExpressionImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JExpression"), "implements com.sun.codemodel.internal.JExpression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_instanceof"), "declares _instanceof");
        check(ms.contains("band"), "declares band");
        check(ms.contains("bor"), "declares bor");
        check(ms.contains("cand"), "declares cand");
        check(ms.contains("complement"), "declares complement");
        check(ms.contains("component"), "declares component");
        check(ms.contains("cor"), "declares cor");
        check(ms.contains("decr"), "declares decr");
        check(ms.contains("div"), "declares div");
        check(ms.contains("eq"), "declares eq");
        check(ms.contains("gt"), "declares gt");
        check(ms.contains("gte"), "declares gte");
        check(ms.contains("incr"), "declares incr");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("lt"), "declares lt");
        check(ms.contains("lte"), "declares lte");
        check(ms.contains("minus"), "declares minus");
        check(ms.contains("mod"), "declares mod");
        check(ms.contains("mul"), "declares mul");
        check(ms.contains("ne"), "declares ne");
        check(ms.contains("not"), "declares not");
        check(ms.contains("plus"), "declares plus");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("shl"), "declares shl");
        check(ms.contains("shr"), "declares shr");
        check(ms.contains("shrz"), "declares shrz");
        check(ms.contains("xor"), "declares xor");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
