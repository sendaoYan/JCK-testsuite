/*
 * @test
 * @summary jdk.nashorn.internal.ir.Node conformance: hierarchy and declared members via reflection.
 * @run main NodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.Node");
        check(c.getName().equals("jdk.nashorn.internal.ir.Node"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("ensureUniqueLabels"), "declares ensureUniqueLabels");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getFinish"), "declares getFinish");
        check(ms.contains("getStart"), "declares getStart");
        check(ms.contains("getToken"), "declares getToken");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isAssignment"), "declares isAssignment");
        check(ms.contains("isLoop"), "declares isLoop");
        check(ms.contains("isTokenType"), "declares isTokenType");
        check(ms.contains("length"), "declares length");
        check(ms.contains("position"), "declares position");
        check(ms.contains("replaceInLexicalContext"), "declares replaceInLexicalContext");
        check(ms.contains("setFinish"), "declares setFinish");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("tokenType"), "declares tokenType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NO_FINISH"), "declares field NO_FINISH");
        check(fs.contains("NO_LINE_NUMBER"), "declares field NO_LINE_NUMBER");
        check(fs.contains("NO_TOKEN"), "declares field NO_TOKEN");
        check(fs.contains("finish"), "declares field finish");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("start"), "declares field start");
        check(fs.contains("token"), "declares field token");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Node"), "declares ctor(jdk.nashorn.internal.ir.Node)");
        check(hasCtor(c, "long", "int"), "declares ctor(long,int)");
        check(hasCtor(c, "long", "int", "int"), "declares ctor(long,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
