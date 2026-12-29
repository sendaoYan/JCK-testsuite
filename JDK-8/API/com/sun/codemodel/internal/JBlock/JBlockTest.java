/*
 * @test
 * @summary com.sun.codemodel.internal.JBlock conformance: hierarchy and declared members via reflection.
 * @run main JBlockTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JBlockTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JBlock");
        check(c.getName().equals("com.sun.codemodel.internal.JBlock"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.codemodel.internal.JGenerable"), "implements com.sun.codemodel.internal.JGenerable");
        check(in.contains("com.sun.codemodel.internal.JStatement"), "implements com.sun.codemodel.internal.JStatement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_break"), "declares _break");
        check(ms.contains("_continue"), "declares _continue");
        check(ms.contains("_do"), "declares _do");
        check(ms.contains("_for"), "declares _for");
        check(ms.contains("_if"), "declares _if");
        check(ms.contains("_return"), "declares _return");
        check(ms.contains("_switch"), "declares _switch");
        check(ms.contains("_throw"), "declares _throw");
        check(ms.contains("_try"), "declares _try");
        check(ms.contains("_while"), "declares _while");
        check(ms.contains("add"), "declares add");
        check(ms.contains("assign"), "declares assign");
        check(ms.contains("assignPlus"), "declares assignPlus");
        check(ms.contains("block"), "declares block");
        check(ms.contains("decl"), "declares decl");
        check(ms.contains("directStatement"), "declares directStatement");
        check(ms.contains("forEach"), "declares forEach");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generateBody"), "declares generateBody");
        check(ms.contains("getContents"), "declares getContents");
        check(ms.contains("insert"), "declares insert");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("label"), "declares label");
        check(ms.contains("pos"), "declares pos");
        check(ms.contains("state"), "declares state");
        check(ms.contains("staticInvoke"), "declares staticInvoke");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bracesRequired"), "declares field bracesRequired");
        check(fs.contains("content"), "declares field content");
        check(fs.contains("indentRequired"), "declares field indentRequired");
        check(fs.contains("pos"), "declares field pos");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean", "boolean"), "declares ctor(boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
