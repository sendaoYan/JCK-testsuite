/*
 * @test
 * @summary sun.tools.util.ModifierFilter conformance: hierarchy and declared members via reflection.
 * @run main ModifierFilterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModifierFilterTest {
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
        Class<?> c = load("sun.tools.util.ModifierFilter");
        check(c.getName().equals("sun.tools.util.ModifierFilter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.reflect.Modifier"), "superclass java.lang.reflect.Modifier");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkClass"), "declares checkClass");
        check(ms.contains("checkMember"), "declares checkMember");
        check(ms.contains("checkModifier"), "declares checkModifier");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ACCESS_BITS"), "declares field ACCESS_BITS");
        check(fs.contains("ALL_ACCESS"), "declares field ALL_ACCESS");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("cannot"), "declares field cannot");
        check(fs.contains("must"), "declares field must");
        check(fs.contains("oneOf"), "declares field oneOf");
        check(hasCtor(c, "long"), "declares ctor(long)");
        check(hasCtor(c, "long", "long", "long"), "declares ctor(long,long,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
