/*
 * @test
 * @summary com.sun.codemodel.internal.JExpr conformance: hierarchy and declared members via reflection.
 * @run main JExprTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JExprTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JExpr");
        check(c.getName().equals("com.sun.codemodel.internal.JExpr"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_new"), "declares _new");
        check(ms.contains("_null"), "declares _null");
        check(ms.contains("_super"), "declares _super");
        check(ms.contains("_this"), "declares _this");
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("assignPlus"), "declares assignPlus");
        check(ms.contains("cast"), "declares cast");
        check(ms.contains("component"), "declares component");
        check(ms.contains("direct"), "declares direct");
        check(ms.contains("dotclass"), "declares dotclass");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("lit"), "declares lit");
        check(ms.contains("newArray"), "declares newArray");
        check(ms.contains("quotify"), "declares quotify");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("refthis"), "declares refthis");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("TRUE"), "declares field TRUE");
        check(fs.contains("__null"), "declares field __null");
        check(fs.contains("__super"), "declares field __super");
        check(fs.contains("__this"), "declares field __this");
        check(fs.contains("charEscape"), "declares field charEscape");
        check(fs.contains("charMacro"), "declares field charMacro");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
