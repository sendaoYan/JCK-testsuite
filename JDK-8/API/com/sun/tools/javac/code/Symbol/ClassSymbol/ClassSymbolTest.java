/*
 * @test
 * @summary com.sun.tools.javac.code.Symbol.ClassSymbol conformance: hierarchy and declared members via reflection.
 * @run main ClassSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassSymbolTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Symbol$ClassSymbol");
        check(c.getName().equals("com.sun.tools.javac.code.Symbol$ClassSymbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Symbol$TypeSymbol"), "superclass com.sun.tools.javac.code.Symbol$TypeSymbol");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.lang.model.element.TypeElement"), "implements javax.lang.model.element.TypeElement");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("className"), "declares className");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("flags"), "declares flags");
        check(ms.contains("flatName"), "declares flatName");
        check(ms.contains("getAttribute"), "declares getAttribute");
        check(ms.contains("getInheritedAnnotations"), "declares getInheritedAnnotations");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getNestingKind"), "declares getNestingKind");
        check(ms.contains("getQualifiedName"), "declares getQualifiedName");
        check(ms.contains("getRawAttributes"), "declares getRawAttributes");
        check(ms.contains("getRawTypeAttributes"), "declares getRawTypeAttributes");
        check(ms.contains("getSuperClassToSearchForAnnotations"), "declares getSuperClassToSearchForAnnotations");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("isSubClass"), "declares isSubClass");
        check(ms.contains("markAbstractIfNeeded"), "declares markAbstractIfNeeded");
        check(ms.contains("members"), "declares members");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classfile"), "declares field classfile");
        check(fs.contains("flatname"), "declares field flatname");
        check(fs.contains("fullname"), "declares field fullname");
        check(fs.contains("members_field"), "declares field members_field");
        check(fs.contains("pool"), "declares field pool");
        check(fs.contains("sourcefile"), "declares field sourcefile");
        check(fs.contains("trans_local"), "declares field trans_local");
        check(hasCtor(c, "long", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.code.Symbol"), "declares ctor(long,com.sun.tools.javac.util.Name,com.sun.tools.javac.code.Symbol)");
        check(hasCtor(c, "long", "com.sun.tools.javac.util.Name", "com.sun.tools.javac.code.Type", "com.sun.tools.javac.code.Symbol"), "declares ctor(long,com.sun.tools.javac.util.Name,com.sun.tools.javac.code.Type,com.sun.tools.javac.code.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
