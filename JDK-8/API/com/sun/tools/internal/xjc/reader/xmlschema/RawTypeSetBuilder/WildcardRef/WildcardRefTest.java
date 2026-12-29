/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder.WildcardRef conformance: hierarchy and declared members via reflection.
 * @run main WildcardRefTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WildcardRefTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder$WildcardRef");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder$WildcardRef"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.RawTypeSet$Ref"), "superclass com.sun.tools.internal.xjc.reader.RawTypeSet$Ref");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeType"), "declares canBeType");
        check(ms.contains("getMode"), "declares getMode");
        check(ms.contains("id"), "declares id");
        check(ms.contains("isListOfValues"), "declares isListOfValues");
        check(ms.contains("toElementRef"), "declares toElementRef");
        check(ms.contains("toTypeRef"), "declares toTypeRef");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("mode"), "declares field mode");
        check(hasCtor(c, "com.sun.xml.internal.bind.v2.model.core.WildcardMode"), "declares ctor(com.sun.xml.internal.bind.v2.model.core.WildcardMode)");
        check(hasCtor(c, "com.sun.xml.internal.xsom.XSWildcard"), "declares ctor(com.sun.xml.internal.xsom.XSWildcard)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
