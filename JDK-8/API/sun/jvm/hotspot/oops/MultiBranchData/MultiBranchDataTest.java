/*
 * @test
 * @summary sun.jvm.hotspot.oops.MultiBranchData conformance: hierarchy and declared members via reflection.
 * @run main MultiBranchDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MultiBranchDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.MultiBranchData");
        check(c.getName().equals("sun.jvm.hotspot.oops.MultiBranchData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.ArrayData"), "superclass sun.jvm.hotspot.oops.ArrayData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("caseArrayOffset"), "declares caseArrayOffset");
        check(ms.contains("caseCountOffset"), "declares caseCountOffset");
        check(ms.contains("countAt"), "declares countAt");
        check(ms.contains("defaultCount"), "declares defaultCount");
        check(ms.contains("defaultCountOffset"), "declares defaultCountOffset");
        check(ms.contains("defaultDisplacement"), "declares defaultDisplacement");
        check(ms.contains("defaultDisplacementOffset"), "declares defaultDisplacementOffset");
        check(ms.contains("displacementAt"), "declares displacementAt");
        check(ms.contains("numberOfCases"), "declares numberOfCases");
        check(ms.contains("perCaseSize"), "declares perCaseSize");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("relativeCountOffset"), "declares relativeCountOffset");
        check(ms.contains("relativeDisplacementOffset"), "declares relativeDisplacementOffset");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("caseArrayStart"), "declares field caseArrayStart");
        check(fs.contains("defaultCountOffSet"), "declares field defaultCountOffSet");
        check(fs.contains("defaultDisaplacementOffSet"), "declares field defaultDisaplacementOffSet");
        check(fs.contains("perCaseCellCount"), "declares field perCaseCellCount");
        check(fs.contains("relativeCountOffSet"), "declares field relativeCountOffSet");
        check(fs.contains("relativeDisplacementOffSet"), "declares field relativeDisplacementOffSet");
        check(hasCtor(c, "sun.jvm.hotspot.oops.DataLayout"), "declares ctor(sun.jvm.hotspot.oops.DataLayout)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
