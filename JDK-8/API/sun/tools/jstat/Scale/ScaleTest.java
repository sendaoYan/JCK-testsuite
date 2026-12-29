/*
 * @test
 * @summary sun.tools.jstat.Scale conformance: hierarchy and declared members via reflection.
 * @run main ScaleTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScaleTest {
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
        Class<?> c = load("sun.tools.jstat.Scale");
        check(c.getName().equals("sun.tools.jstat.Scale"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFactor"), "declares getFactor");
        check(ms.contains("keySet"), "declares keySet");
        check(ms.contains("scale"), "declares scale");
        check(ms.contains("toScale"), "declares toScale");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GIGA"), "declares field GIGA");
        check(fs.contains("HOUR"), "declares field HOUR");
        check(fs.contains("HOUR2"), "declares field HOUR2");
        check(fs.contains("KILO"), "declares field KILO");
        check(fs.contains("MEGA"), "declares field MEGA");
        check(fs.contains("MICRO"), "declares field MICRO");
        check(fs.contains("MILLI"), "declares field MILLI");
        check(fs.contains("MINUTES"), "declares field MINUTES");
        check(fs.contains("MSEC"), "declares field MSEC");
        check(fs.contains("NANO"), "declares field NANO");
        check(fs.contains("NSEC"), "declares field NSEC");
        check(fs.contains("PERCENT"), "declares field PERCENT");
        check(fs.contains("PETA"), "declares field PETA");
        check(fs.contains("PICO"), "declares field PICO");
        check(fs.contains("PSEC"), "declares field PSEC");
        check(fs.contains("RAW"), "declares field RAW");
        check(fs.contains("SEC"), "declares field SEC");
        check(fs.contains("SEC2"), "declares field SEC2");
        check(fs.contains("TERA"), "declares field TERA");
        check(fs.contains("USEC"), "declares field USEC");
        check(fs.contains("factor"), "declares field factor");
        check(fs.contains("map"), "declares field map");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nextOrdinal"), "declares field nextOrdinal");
        check(fs.contains("ordinal"), "declares field ordinal");
        check(hasCtor(c, "java.lang.String", "double"), "declares ctor(java.lang.String,double)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
