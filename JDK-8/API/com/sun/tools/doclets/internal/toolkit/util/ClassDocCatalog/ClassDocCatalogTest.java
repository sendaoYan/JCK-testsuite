/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.ClassDocCatalog conformance: hierarchy and declared members via reflection.
 * @run main ClassDocCatalogTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassDocCatalogTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.ClassDocCatalog");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.ClassDocCatalog"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClass"), "declares addClass");
        check(ms.contains("addClassDoc"), "declares addClassDoc");
        check(ms.contains("allClasses"), "declares allClasses");
        check(ms.contains("annotationTypes"), "declares annotationTypes");
        check(ms.contains("enums"), "declares enums");
        check(ms.contains("errors"), "declares errors");
        check(ms.contains("exceptions"), "declares exceptions");
        check(ms.contains("getArray"), "declares getArray");
        check(ms.contains("init"), "declares init");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("isKnownPackage"), "declares isKnownPackage");
        check(ms.contains("ordinaryClasses"), "declares ordinaryClasses");
        check(ms.contains("packageNames"), "declares packageNames");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allClasses"), "declares field allClasses");
        check(fs.contains("annotationTypes"), "declares field annotationTypes");
        check(fs.contains("configuration"), "declares field configuration");
        check(fs.contains("enums"), "declares field enums");
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("exceptions"), "declares field exceptions");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("ordinaryClasses"), "declares field ordinaryClasses");
        check(fs.contains("packageSet"), "declares field packageSet");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "[Lcom.sun.javadoc.ClassDoc;", "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor([Lcom.sun.javadoc.ClassDoc;,com.sun.tools.doclets.internal.toolkit.Configuration)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
