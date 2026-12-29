/*
 * @test
 * @summary sun.tools.java.BinaryClass conformance: hierarchy and declared members via reflection.
 * @run main BinaryClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BinaryClassTest {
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
        Class<?> c = load("sun.tools.java.BinaryClass");
        check(c.getName().equals("sun.tools.java.BinaryClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.ClassDefinition"), "superclass sun.tools.java.ClassDefinition");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDependency"), "declares addDependency");
        check(ms.contains("basicCheck"), "declares basicCheck");
        check(ms.contains("getAttribute"), "declares getAttribute");
        check(ms.contains("getConstants"), "declares getConstants");
        check(ms.contains("getDependencies"), "declares getDependencies");
        check(ms.contains("initInner"), "declares initInner");
        check(ms.contains("initInnerClasses"), "declares initInnerClasses");
        check(ms.contains("initOuter"), "declares initOuter");
        check(ms.contains("load"), "declares load");
        check(ms.contains("loadNested"), "declares loadNested");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("atts"), "declares field atts");
        check(fs.contains("basicCheckDone"), "declares field basicCheckDone");
        check(fs.contains("basicChecking"), "declares field basicChecking");
        check(fs.contains("cpool"), "declares field cpool");
        check(fs.contains("dependencies"), "declares field dependencies");
        check(fs.contains("haveLoadedNested"), "declares field haveLoadedNested");
        check(hasCtor(c, "java.lang.Object", "sun.tools.java.ClassDeclaration", "int", "sun.tools.java.ClassDeclaration", "[Lsun.tools.java.ClassDeclaration;", "java.util.Vector"), "declares ctor(java.lang.Object,sun.tools.java.ClassDeclaration,int,sun.tools.java.ClassDeclaration,[Lsun.tools.java.ClassDeclaration;,java.util.Vector)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
