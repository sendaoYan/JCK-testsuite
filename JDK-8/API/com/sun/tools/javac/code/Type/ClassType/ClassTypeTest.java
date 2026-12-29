/*
 * @test
 * @summary com.sun.tools.javac.code.Type.ClassType conformance: hierarchy and declared members via reflection.
 * @run main ClassTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTypeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type$ClassType");
        check(c.getName().equals("com.sun.tools.javac.code.Type$ClassType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Type"), "superclass com.sun.tools.javac.code.Type");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.type.DeclaredType"), "implements javax.lang.model.type.DeclaredType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("allparams"), "declares allparams");
        check(ms.contains("className"), "declares className");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("constType"), "declares constType");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("getEnclosingType"), "declares getEnclosingType");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getTypeArguments"), "declares getTypeArguments");
        check(ms.contains("hasErasedSupertypes"), "declares hasErasedSupertypes");
        check(ms.contains("isErroneous"), "declares isErroneous");
        check(ms.contains("isNullOrReference"), "declares isNullOrReference");
        check(ms.contains("isParameterized"), "declares isParameterized");
        check(ms.contains("isRaw"), "declares isRaw");
        check(ms.contains("isReference"), "declares isReference");
        check(ms.contains("map"), "declares map");
        check(ms.contains("setEnclosingType"), "declares setEnclosingType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("all_interfaces_field"), "declares field all_interfaces_field");
        check(fs.contains("allparams_field"), "declares field allparams_field");
        check(fs.contains("interfaces_field"), "declares field interfaces_field");
        check(fs.contains("outer_field"), "declares field outer_field");
        check(fs.contains("rank_field"), "declares field rank_field");
        check(fs.contains("supertype_field"), "declares field supertype_field");
        check(fs.contains("typarams_field"), "declares field typarams_field");
        check(hasCtor(c, "com.sun.tools.javac.code.Type", "com.sun.tools.javac.util.List", "com.sun.tools.javac.code.Symbol$TypeSymbol"), "declares ctor(com.sun.tools.javac.code.Type,com.sun.tools.javac.util.List,com.sun.tools.javac.code.Symbol$TypeSymbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
