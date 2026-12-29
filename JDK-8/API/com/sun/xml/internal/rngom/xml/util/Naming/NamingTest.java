/*
 * @test
 * @summary com.sun.xml.internal.rngom.xml.util.Naming conformance: hierarchy and declared members via reflection.
 * @run main NamingTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NamingTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.xml.util.Naming");
        check(c.getName().equals("com.sun.xml.internal.rngom.xml.util.Naming"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isName"), "declares isName");
        check(ms.contains("isNameChar"), "declares isNameChar");
        check(ms.contains("isNameCharNs"), "declares isNameCharNs");
        check(ms.contains("isNameStartChar"), "declares isNameStartChar");
        check(ms.contains("isNameStartCharNs"), "declares isNameStartCharNs");
        check(ms.contains("isNcname"), "declares isNcname");
        check(ms.contains("isNmtoken"), "declares isNmtoken");
        check(ms.contains("isQname"), "declares isQname");
        check(ms.contains("setCharType"), "declares setCharType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CT_NAME"), "declares field CT_NAME");
        check(fs.contains("CT_NMSTRT"), "declares field CT_NMSTRT");
        check(fs.contains("charTypeTable"), "declares field charTypeTable");
        check(fs.contains("nameRanges"), "declares field nameRanges");
        check(fs.contains("nameSingles"), "declares field nameSingles");
        check(fs.contains("nameStartRanges"), "declares field nameStartRanges");
        check(fs.contains("nameStartSingles"), "declares field nameStartSingles");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
