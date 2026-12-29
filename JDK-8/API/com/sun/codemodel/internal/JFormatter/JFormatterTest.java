/*
 * @test
 * @summary com.sun.codemodel.internal.JFormatter conformance: hierarchy and declared members via reflection.
 * @run main JFormatterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JFormatterTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JFormatter");
        check(c.getName().equals("com.sun.codemodel.internal.JFormatter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("b"), "declares b");
        check(ms.contains("close"), "declares close");
        check(ms.contains("d"), "declares d");
        check(ms.contains("g"), "declares g");
        check(ms.contains("i"), "declares i");
        check(ms.contains("id"), "declares id");
        check(ms.contains("isPrinting"), "declares isPrinting");
        check(ms.contains("needSpace"), "declares needSpace");
        check(ms.contains("nl"), "declares nl");
        check(ms.contains("o"), "declares o");
        check(ms.contains("p"), "declares p");
        check(ms.contains("s"), "declares s");
        check(ms.contains("spaceIfNeeded"), "declares spaceIfNeeded");
        check(ms.contains("supressImport"), "declares supressImport");
        check(ms.contains("t"), "declares t");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLOSE_TYPE_ARGS"), "declares field CLOSE_TYPE_ARGS");
        check(fs.contains("atBeginningOfLine"), "declares field atBeginningOfLine");
        check(fs.contains("collectedReferences"), "declares field collectedReferences");
        check(fs.contains("importedClasses"), "declares field importedClasses");
        check(fs.contains("indentLevel"), "declares field indentLevel");
        check(fs.contains("indentSpace"), "declares field indentSpace");
        check(fs.contains("javaLang"), "declares field javaLang");
        check(fs.contains("lastChar"), "declares field lastChar");
        check(fs.contains("mode"), "declares field mode");
        check(fs.contains("pw"), "declares field pw");
        check(hasCtor(c, "java.io.PrintWriter"), "declares ctor(java.io.PrintWriter)");
        check(hasCtor(c, "java.io.PrintWriter", "java.lang.String"), "declares ctor(java.io.PrintWriter,java.lang.String)");
        check(hasCtor(c, "java.io.Writer"), "declares ctor(java.io.Writer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
