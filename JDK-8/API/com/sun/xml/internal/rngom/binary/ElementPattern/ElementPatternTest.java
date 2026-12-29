/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.ElementPattern conformance: hierarchy and declared members via reflection.
 * @run main ElementPatternTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ElementPatternTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.ElementPattern");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.ElementPattern"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.rngom.binary.Pattern"), "superclass com.sun.xml.internal.rngom.binary.Pattern");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("checkRecursion"), "declares checkRecursion");
        check(ms.contains("checkRestrictions"), "declares checkRestrictions");
        check(ms.contains("expand"), "declares expand");
        check(ms.contains("getContent"), "declares getContent");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getNameClass"), "declares getNameClass");
        check(ms.contains("samePattern"), "declares samePattern");
        check(ms.contains("setContent"), "declares setContent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("checkedRestrictions"), "declares field checkedRestrictions");
        check(fs.contains("expanded"), "declares field expanded");
        check(fs.contains("loc"), "declares field loc");
        check(fs.contains("nameClass"), "declares field nameClass");
        check(fs.contains("origNameClass"), "declares field origNameClass");
        check(fs.contains("p"), "declares field p");
        check(hasCtor(c, "com.sun.xml.internal.rngom.nc.NameClass", "com.sun.xml.internal.rngom.binary.Pattern", "org.xml.sax.Locator"), "declares ctor(com.sun.xml.internal.rngom.nc.NameClass,com.sun.xml.internal.rngom.binary.Pattern,org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
