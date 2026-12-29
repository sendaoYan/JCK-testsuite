/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.RefPattern conformance: hierarchy and declared members via reflection.
 * @run main RefPatternTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RefPatternTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.RefPattern");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.RefPattern"), "binary name");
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
        check(ms.contains("expand"), "declares expand");
        check(ms.contains("getCombineType"), "declares getCombineType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPattern"), "declares getPattern");
        check(ms.contains("getRefLocator"), "declares getRefLocator");
        check(ms.contains("getReplacementStatus"), "declares getReplacementStatus");
        check(ms.contains("isCombineImplicit"), "declares isCombineImplicit");
        check(ms.contains("samePattern"), "declares samePattern");
        check(ms.contains("setCombineImplicit"), "declares setCombineImplicit");
        check(ms.contains("setCombineType"), "declares setCombineType");
        check(ms.contains("setPattern"), "declares setPattern");
        check(ms.contains("setRefLocator"), "declares setRefLocator");
        check(ms.contains("setReplacementStatus"), "declares setReplacementStatus");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMBINE_CHOICE"), "declares field COMBINE_CHOICE");
        check(fs.contains("COMBINE_INTERLEAVE"), "declares field COMBINE_INTERLEAVE");
        check(fs.contains("COMBINE_NONE"), "declares field COMBINE_NONE");
        check(fs.contains("REPLACEMENT_IGNORE"), "declares field REPLACEMENT_IGNORE");
        check(fs.contains("REPLACEMENT_KEEP"), "declares field REPLACEMENT_KEEP");
        check(fs.contains("REPLACEMENT_REQUIRE"), "declares field REPLACEMENT_REQUIRE");
        check(fs.contains("checkRecursionDepth"), "declares field checkRecursionDepth");
        check(fs.contains("combineImplicit"), "declares field combineImplicit");
        check(fs.contains("combineType"), "declares field combineType");
        check(fs.contains("expanded"), "declares field expanded");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("p"), "declares field p");
        check(fs.contains("refLoc"), "declares field refLoc");
        check(fs.contains("replacementStatus"), "declares field replacementStatus");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
