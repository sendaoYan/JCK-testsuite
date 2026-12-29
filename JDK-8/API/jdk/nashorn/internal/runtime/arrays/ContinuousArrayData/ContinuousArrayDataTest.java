/*
 * @test
 * @summary jdk.nashorn.internal.runtime.arrays.ContinuousArrayData conformance: hierarchy and declared members via reflection.
 * @run main ContinuousArrayDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ContinuousArrayDataTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.arrays.ContinuousArrayData");
        check(c.getName().equals("jdk.nashorn.internal.runtime.arrays.ContinuousArrayData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.arrays.ArrayData"), "superclass jdk.nashorn.internal.runtime.arrays.ArrayData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("fastConcat"), "declares fastConcat");
        check(ms.contains("fastPopDouble"), "declares fastPopDouble");
        check(ms.contains("fastPopInt"), "declares fastPopInt");
        check(ms.contains("fastPopObject"), "declares fastPopObject");
        check(ms.contains("fastPush"), "declares fastPush");
        check(ms.contains("findFastGetIndexMethod"), "declares findFastGetIndexMethod");
        check(ms.contains("findFastSetIndexMethod"), "declares findFastSetIndexMethod");
        check(ms.contains("getBoxedElementType"), "declares getBoxedElementType");
        check(ms.contains("getContinuousElementGetter"), "declares getContinuousElementGetter");
        check(ms.contains("getContinuousElementSetter"), "declares getContinuousElementSetter");
        check(ms.contains("getElementGetter"), "declares getElementGetter");
        check(ms.contains("getElementSetter"), "declares getElementSetter");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getOptimisticType"), "declares getOptimisticType");
        check(ms.contains("guard"), "declares guard");
        check(ms.contains("hasRoomFor"), "declares hasRoomFor");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("throwHas"), "declares throwHas");
        check(ms.contains("widest"), "declares widest");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FAST_ACCESS_GUARD"), "declares field FAST_ACCESS_GUARD");
        check(hasCtor(c, "long"), "declares ctor(long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
