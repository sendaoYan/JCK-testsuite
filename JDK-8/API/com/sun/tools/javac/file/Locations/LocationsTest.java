/*
 * @test
 * @summary com.sun.tools.javac.file.Locations conformance: hierarchy and declared members via reflection.
 * @run main LocationsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocationsTest {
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
        Class<?> c = load("com.sun.tools.javac.file.Locations");
        check(c.getName().equals("com.sun.tools.javac.file.Locations"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bootClassPath"), "declares bootClassPath");
        check(ms.contains("fileToURL"), "declares fileToURL");
        check(ms.contains("getHandler"), "declares getHandler");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getOutputLocation"), "declares getOutputLocation");
        check(ms.contains("getPathEntries"), "declares getPathEntries");
        check(ms.contains("handleOption"), "declares handleOption");
        check(ms.contains("initHandlers"), "declares initHandlers");
        check(ms.contains("isArchive"), "declares isArchive");
        check(ms.contains("isDefaultBootClassPath"), "declares isDefaultBootClassPath");
        check(ms.contains("isDefaultBootClassPathRtJar"), "declares isDefaultBootClassPathRtJar");
        check(ms.contains("lazy"), "declares lazy");
        check(ms.contains("pathToURLs"), "declares pathToURLs");
        check(ms.contains("setLocation"), "declares setLocation");
        check(ms.contains("sourcePath"), "declares sourcePath");
        check(ms.contains("update"), "declares update");
        check(ms.contains("userClassPath"), "declares userClassPath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("fsInfo"), "declares field fsInfo");
        check(fs.contains("handlersForLocation"), "declares field handlersForLocation");
        check(fs.contains("handlersForOption"), "declares field handlersForOption");
        check(fs.contains("inited"), "declares field inited");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("warn"), "declares field warn");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
