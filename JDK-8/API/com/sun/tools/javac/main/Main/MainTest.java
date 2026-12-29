/*
 * @test
 * @summary com.sun.tools.javac.main.Main conformance: hierarchy and declared members via reflection.
 * @run main MainTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MainTest {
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
        Class<?> c = load("com.sun.tools.javac.main.Main");
        check(c.getName().equals("com.sun.tools.javac.main.Main"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apMessage"), "declares apMessage");
        check(ms.contains("bugMessage"), "declares bugMessage");
        check(ms.contains("checkDirectory"), "declares checkDirectory");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("error"), "declares error");
        check(ms.contains("feMessage"), "declares feMessage");
        check(ms.contains("getOption"), "declares getOption");
        check(ms.contains("ioMessage"), "declares ioMessage");
        check(ms.contains("pluginMessage"), "declares pluginMessage");
        check(ms.contains("processArgs"), "declares processArgs");
        check(ms.contains("resourceMessage"), "declares resourceMessage");
        check(ms.contains("setAPIMode"), "declares setAPIMode");
        check(ms.contains("setOptions"), "declares setOptions");
        check(ms.contains("showClass"), "declares showClass");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("apiMode"), "declares field apiMode");
        check(fs.contains("classnames"), "declares field classnames");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("filenames"), "declares field filenames");
        check(fs.contains("javacBundleName"), "declares field javacBundleName");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("optionHelper"), "declares field optionHelper");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("ownName"), "declares field ownName");
        check(fs.contains("recognizedOptions"), "declares field recognizedOptions");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.io.PrintWriter"), "declares ctor(java.lang.String,java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
