/*
 * @test
 * @summary com.sun.tools.javac.code.TypeAnnotationPosition conformance: hierarchy and declared members via reflection.
 * @run main TypeAnnotationPositionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeAnnotationPositionTest {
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
        Class<?> c = load("com.sun.tools.javac.code.TypeAnnotationPosition");
        check(c.getName().equals("com.sun.tools.javac.code.TypeAnnotationPosition"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("emitToClassfile"), "declares emitToClassfile");
        check(ms.contains("getBinaryFromTypePath"), "declares getBinaryFromTypePath");
        check(ms.contains("getTypePathFromBinary"), "declares getTypePathFromBinary");
        check(ms.contains("matchesPos"), "declares matchesPos");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("updatePosOffset"), "declares updatePosOffset");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bound_index"), "declares field bound_index");
        check(fs.contains("exception_index"), "declares field exception_index");
        check(fs.contains("isValidOffset"), "declares field isValidOffset");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("lvarIndex"), "declares field lvarIndex");
        check(fs.contains("lvarLength"), "declares field lvarLength");
        check(fs.contains("lvarOffset"), "declares field lvarOffset");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("onLambda"), "declares field onLambda");
        check(fs.contains("parameter_index"), "declares field parameter_index");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("type_index"), "declares field type_index");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
