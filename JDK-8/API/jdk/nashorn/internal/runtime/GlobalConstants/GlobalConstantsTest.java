/*
 * @test
 * @summary jdk.nashorn.internal.runtime.GlobalConstants conformance: hierarchy and declared members via reflection.
 * @run main GlobalConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GlobalConstantsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.GlobalConstants");
        check(c.getName().equals("jdk.nashorn.internal.runtime.GlobalConstants"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("constantGetter"), "declares constantGetter");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("findGetMethod"), "declares findGetMethod");
        check(ms.contains("findSetMethod"), "declares findSetMethod");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getOrCreateSwitchPoint"), "declares getOrCreateSwitchPoint");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("invalidateAll"), "declares invalidateAll");
        check(ms.contains("invalidateForever"), "declares invalidateForever");
        check(ms.contains("invalidateSwitchPoint"), "declares invalidateSwitchPoint");
        check(ms.contains("isGlobalSetter"), "declares isGlobalSetter");
        check(ms.contains("receiverGuard"), "declares receiverGuard");
        check(ms.contains("staticConstantGetter"), "declares staticConstantGetter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GLOBAL_ONLY"), "declares field GLOBAL_ONLY");
        check(fs.contains("INVALIDATE_SP"), "declares field INVALIDATE_SP");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("RECEIVER_GUARD"), "declares field RECEIVER_GUARD");
        check(fs.contains("invalidatedForever"), "declares field invalidatedForever");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("map"), "declares field map");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.logging.DebugLogger"), "declares ctor(jdk.nashorn.internal.runtime.logging.DebugLogger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
