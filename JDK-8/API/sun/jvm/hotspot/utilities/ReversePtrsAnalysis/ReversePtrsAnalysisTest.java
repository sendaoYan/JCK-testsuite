/*
 * @test
 * @summary sun.jvm.hotspot.utilities.ReversePtrsAnalysis conformance: hierarchy and declared members via reflection.
 * @run main ReversePtrsAnalysisTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ReversePtrsAnalysisTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.ReversePtrsAnalysis");
        check(c.getName().equals("sun.jvm.hotspot.utilities.ReversePtrsAnalysis"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("doJNIHandleBlock"), "declares doJNIHandleBlock");
        check(ms.contains("doStack"), "declares doStack");
        check(ms.contains("markAndTraverse"), "declares markAndTraverse");
        check(ms.contains("printHeader"), "declares printHeader");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setHeapProgressThunk"), "declares setHeapProgressThunk");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("MINIMUM_NOTIFICATION_FRACTION"), "declares field MINIMUM_NOTIFICATION_FRACTION");
        check(fs.contains("depth"), "declares field depth");
        check(fs.contains("heap"), "declares field heap");
        check(fs.contains("lastNotificationFraction"), "declares field lastNotificationFraction");
        check(fs.contains("markBits"), "declares field markBits");
        check(fs.contains("progressThunk"), "declares field progressThunk");
        check(fs.contains("rp"), "declares field rp");
        check(fs.contains("usedSize"), "declares field usedSize");
        check(fs.contains("visitedSize"), "declares field visitedSize");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
