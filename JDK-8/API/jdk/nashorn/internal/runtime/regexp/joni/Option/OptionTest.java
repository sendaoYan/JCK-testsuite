/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.Option conformance: hierarchy and declared members via reflection.
 * @run main OptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.Option");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.Option"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isCaptureGroup"), "declares isCaptureGroup");
        check(ms.contains("isDontCaptureGroup"), "declares isDontCaptureGroup");
        check(ms.contains("isDynamic"), "declares isDynamic");
        check(ms.contains("isExtend"), "declares isExtend");
        check(ms.contains("isFindCondition"), "declares isFindCondition");
        check(ms.contains("isFindLongest"), "declares isFindLongest");
        check(ms.contains("isFindNotEmpty"), "declares isFindNotEmpty");
        check(ms.contains("isIgnoreCase"), "declares isIgnoreCase");
        check(ms.contains("isMultiline"), "declares isMultiline");
        check(ms.contains("isNegateSingleline"), "declares isNegateSingleline");
        check(ms.contains("isNotBol"), "declares isNotBol");
        check(ms.contains("isNotEol"), "declares isNotEol");
        check(ms.contains("isPosixRegion"), "declares isPosixRegion");
        check(ms.contains("isSingleline"), "declares isSingleline");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CAPTURE_GROUP"), "declares field CAPTURE_GROUP");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DONT_CAPTURE_GROUP"), "declares field DONT_CAPTURE_GROUP");
        check(fs.contains("EXTEND"), "declares field EXTEND");
        check(fs.contains("FIND_LONGEST"), "declares field FIND_LONGEST");
        check(fs.contains("FIND_NOT_EMPTY"), "declares field FIND_NOT_EMPTY");
        check(fs.contains("IGNORECASE"), "declares field IGNORECASE");
        check(fs.contains("MAXBIT"), "declares field MAXBIT");
        check(fs.contains("MULTILINE"), "declares field MULTILINE");
        check(fs.contains("NEGATE_SINGLELINE"), "declares field NEGATE_SINGLELINE");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("NOTBOL"), "declares field NOTBOL");
        check(fs.contains("NOTEOL"), "declares field NOTEOL");
        check(fs.contains("POSIX_REGION"), "declares field POSIX_REGION");
        check(fs.contains("SINGLELINE"), "declares field SINGLELINE");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
