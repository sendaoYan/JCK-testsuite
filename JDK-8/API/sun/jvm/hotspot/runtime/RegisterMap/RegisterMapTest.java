/*
 * @test
 * @summary sun.jvm.hotspot.runtime.RegisterMap conformance: hierarchy and declared members via reflection.
 * @run main RegisterMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RegisterMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.RegisterMap");
        check(c.getName().equals("sun.jvm.hotspot.runtime.RegisterMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("clearPD"), "declares clearPD");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("getIncludeArgumentOops"), "declares getIncludeArgumentOops");
        check(ms.contains("getLocation"), "declares getLocation");
        check(ms.contains("getLocationPD"), "declares getLocationPD");
        check(ms.contains("getThread"), "declares getThread");
        check(ms.contains("getUpdateMap"), "declares getUpdateMap");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("initializeFromPD"), "declares initializeFromPD");
        check(ms.contains("initializePD"), "declares initializePD");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("setIncludeArgumentOops"), "declares setIncludeArgumentOops");
        check(ms.contains("setLocation"), "declares setLocation");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("includeArgumentOops"), "declares field includeArgumentOops");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("locationValid"), "declares field locationValid");
        check(fs.contains("locationValidSize"), "declares field locationValidSize");
        check(fs.contains("locationValidTypeSize"), "declares field locationValidTypeSize");
        check(fs.contains("regCount"), "declares field regCount");
        check(fs.contains("thread"), "declares field thread");
        check(fs.contains("updateMap"), "declares field updateMap");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.JavaThread", "boolean"), "declares ctor(sun.jvm.hotspot.runtime.JavaThread,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.RegisterMap"), "declares ctor(sun.jvm.hotspot.runtime.RegisterMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
