/*
 * @test
 * @summary sun.tools.jmap.JMap conformance: hierarchy and declared members via reflection.
 * @run main JMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JMapTest {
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
        Class<?> c = load("sun.tools.jmap.JMap");
        check(c.getName().equals("sun.tools.jmap.JMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("drain"), "declares drain");
        check(ms.contains("dump"), "declares dump");
        check(ms.contains("haveSA"), "declares haveSA");
        check(ms.contains("histo"), "declares histo");
        check(ms.contains("isDumpLiveObjects"), "declares isDumpLiveObjects");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("main"), "declares main");
        check(ms.contains("parseDumpOptions"), "declares parseDumpOptions");
        check(ms.contains("prepend"), "declares prepend");
        check(ms.contains("runTool"), "declares runTool");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALL_OBJECTS_OPTION"), "declares field ALL_OBJECTS_OPTION");
        check(fs.contains("DEFAULT_OPTION"), "declares field DEFAULT_OPTION");
        check(fs.contains("DUMP_OPTION_PREFIX"), "declares field DUMP_OPTION_PREFIX");
        check(fs.contains("FORCE_SA_OPTION"), "declares field FORCE_SA_OPTION");
        check(fs.contains("HISTO_OPTION"), "declares field HISTO_OPTION");
        check(fs.contains("LIVE_HISTO_OPTION"), "declares field LIVE_HISTO_OPTION");
        check(fs.contains("LIVE_OBJECTS_OPTION"), "declares field LIVE_OBJECTS_OPTION");
        check(fs.contains("SA_TOOL_OPTIONS"), "declares field SA_TOOL_OPTIONS");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
