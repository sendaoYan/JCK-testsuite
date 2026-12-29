/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.util.Uri conformance: hierarchy and declared members via reflection.
 * @run main UriTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UriTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.util.Uri");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.util.Uri"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("escapeDisallowedChars"), "declares escapeDisallowedChars");
        check(ms.contains("hasFragmentId"), "declares hasFragmentId");
        check(ms.contains("isAbsolute"), "declares isAbsolute");
        check(ms.contains("isAlpha"), "declares isAlpha");
        check(ms.contains("isDigit"), "declares isDigit");
        check(ms.contains("isExcluded"), "declares isExcluded");
        check(ms.contains("isHexDigit"), "declares isHexDigit");
        check(ms.contains("isSchemeChar"), "declares isSchemeChar");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("isValidFragment"), "declares isValidFragment");
        check(ms.contains("isValidPercent"), "declares isValidPercent");
        check(ms.contains("isValidScheme"), "declares isValidScheme");
        check(ms.contains("resolve"), "declares resolve");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HEX_DIGITS"), "declares field HEX_DIGITS");
        check(fs.contains("excluded"), "declares field excluded");
        check(fs.contains("utf8"), "declares field utf8");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
