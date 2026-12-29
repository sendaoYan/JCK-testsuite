/*
 * @test
 * @summary com.sun.xml.internal.rngom.xml.util.WellKnownNamespaces conformance: hierarchy and declared members via reflection.
 * @run main WellKnownNamespacesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WellKnownNamespacesTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.xml.util.WellKnownNamespaces");
        check(c.getName().equals("com.sun.xml.internal.rngom.xml.util.WellKnownNamespaces"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("RELAX_NG"), "declares field RELAX_NG");
        check(fs.contains("RELAX_NG_0_9"), "declares field RELAX_NG_0_9");
        check(fs.contains("RELAX_NG_COMPATIBILITY_ANNOTATIONS"), "declares field RELAX_NG_COMPATIBILITY_ANNOTATIONS");
        check(fs.contains("RELAX_NG_COMPATIBILITY_DATATYPES"), "declares field RELAX_NG_COMPATIBILITY_DATATYPES");
        check(fs.contains("XML"), "declares field XML");
        check(fs.contains("XMLNS"), "declares field XMLNS");
        check(fs.contains("XML_SCHEMA"), "declares field XML_SCHEMA");
        check(fs.contains("XML_SCHEMA_DATATYPES"), "declares field XML_SCHEMA_DATATYPES");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
