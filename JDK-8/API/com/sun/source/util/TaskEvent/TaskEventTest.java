/*
 * @test
 * @summary com.sun.source.util.TaskEvent conformance: hierarchy and declared members via reflection.
 * @run main TaskEventTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TaskEventTest {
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
        Class<?> c = load("com.sun.source.util.TaskEvent");
        check(c.getName().equals("com.sun.source.util.TaskEvent"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCompilationUnit"), "declares getCompilationUnit");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getSourceFile"), "declares getSourceFile");
        check(ms.contains("getTypeElement"), "declares getTypeElement");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("file"), "declares field file");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("unit"), "declares field unit");
        check(hasCtor(c, "com.sun.source.util.TaskEvent$Kind"), "declares ctor(com.sun.source.util.TaskEvent$Kind)");
        check(hasCtor(c, "com.sun.source.util.TaskEvent$Kind", "com.sun.source.tree.CompilationUnitTree"), "declares ctor(com.sun.source.util.TaskEvent$Kind,com.sun.source.tree.CompilationUnitTree)");
        check(hasCtor(c, "com.sun.source.util.TaskEvent$Kind", "com.sun.source.tree.CompilationUnitTree", "javax.lang.model.element.TypeElement"), "declares ctor(com.sun.source.util.TaskEvent$Kind,com.sun.source.tree.CompilationUnitTree,javax.lang.model.element.TypeElement)");
        check(hasCtor(c, "com.sun.source.util.TaskEvent$Kind", "javax.tools.JavaFileObject"), "declares ctor(com.sun.source.util.TaskEvent$Kind,javax.tools.JavaFileObject)");
        check(hasCtor(c, "com.sun.source.util.TaskEvent$Kind", "javax.tools.JavaFileObject", "com.sun.source.tree.CompilationUnitTree", "javax.lang.model.element.TypeElement"), "declares ctor(com.sun.source.util.TaskEvent$Kind,javax.tools.JavaFileObject,com.sun.source.tree.CompilationUnitTree,javax.lang.model.element.TypeElement)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
