/*
 * @test
 * @summary com.sun.tools.jdi.SunCommandLineLauncher conformance: hierarchy and declared members via reflection.
 * @run main SunCommandLineLauncherTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SunCommandLineLauncherTest {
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
        Class<?> c = load("com.sun.tools.jdi.SunCommandLineLauncher");
        check(c.getName().equals("com.sun.tools.jdi.SunCommandLineLauncher"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.AbstractLauncher"), "superclass com.sun.tools.jdi.AbstractLauncher");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.connect.LaunchingConnector"), "implements com.sun.jdi.connect.LaunchingConnector");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("description"), "declares description");
        check(ms.contains("hasWhitespace"), "declares hasWhitespace");
        check(ms.contains("launch"), "declares launch");
        check(ms.contains("name"), "declares name");
        check(ms.contains("transport"), "declares transport");
        check(ms.contains("transportService"), "declares transportService");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARG_HOME"), "declares field ARG_HOME");
        check(fs.contains("ARG_INIT_SUSPEND"), "declares field ARG_INIT_SUSPEND");
        check(fs.contains("ARG_MAIN"), "declares field ARG_MAIN");
        check(fs.contains("ARG_OPTIONS"), "declares field ARG_OPTIONS");
        check(fs.contains("ARG_QUOTE"), "declares field ARG_QUOTE");
        check(fs.contains("ARG_VM_EXEC"), "declares field ARG_VM_EXEC");
        check(fs.contains("transport"), "declares field transport");
        check(fs.contains("transportService"), "declares field transportService");
        check(fs.contains("usingSharedMemory"), "declares field usingSharedMemory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
