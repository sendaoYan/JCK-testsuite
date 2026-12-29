/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.DocPaths conformance: hierarchy and declared members via reflection.
 * @run main DocPathsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocPathsTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.DocPaths");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.DocPaths"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("indexN"), "declares indexN");
        check(ms.contains("profileFrame"), "declares profileFrame");
        check(ms.contains("profilePackageFrame"), "declares profilePackageFrame");
        check(ms.contains("profilePackageSummary"), "declares profilePackageSummary");
        check(ms.contains("profileSummary"), "declares profileSummary");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLCLASSES_FRAME"), "declares field ALLCLASSES_FRAME");
        check(fs.contains("ALLCLASSES_NOFRAME"), "declares field ALLCLASSES_NOFRAME");
        check(fs.contains("CLASS_USE"), "declares field CLASS_USE");
        check(fs.contains("CONSTANT_VALUES"), "declares field CONSTANT_VALUES");
        check(fs.contains("DEPRECATED_LIST"), "declares field DEPRECATED_LIST");
        check(fs.contains("DOC_FILES"), "declares field DOC_FILES");
        check(fs.contains("HELP_DOC"), "declares field HELP_DOC");
        check(fs.contains("INDEX"), "declares field INDEX");
        check(fs.contains("INDEX_ALL"), "declares field INDEX_ALL");
        check(fs.contains("INDEX_FILES"), "declares field INDEX_FILES");
        check(fs.contains("JAVASCRIPT"), "declares field JAVASCRIPT");
        check(fs.contains("OVERVIEW_FRAME"), "declares field OVERVIEW_FRAME");
        check(fs.contains("OVERVIEW_SUMMARY"), "declares field OVERVIEW_SUMMARY");
        check(fs.contains("OVERVIEW_TREE"), "declares field OVERVIEW_TREE");
        check(fs.contains("PACKAGE_FRAME"), "declares field PACKAGE_FRAME");
        check(fs.contains("PACKAGE_LIST"), "declares field PACKAGE_LIST");
        check(fs.contains("PACKAGE_SUMMARY"), "declares field PACKAGE_SUMMARY");
        check(fs.contains("PACKAGE_TREE"), "declares field PACKAGE_TREE");
        check(fs.contains("PACKAGE_USE"), "declares field PACKAGE_USE");
        check(fs.contains("PROFILE_OVERVIEW_FRAME"), "declares field PROFILE_OVERVIEW_FRAME");
        check(fs.contains("RESOURCES"), "declares field RESOURCES");
        check(fs.contains("SERIALIZED_FORM"), "declares field SERIALIZED_FORM");
        check(fs.contains("SOURCE_OUTPUT"), "declares field SOURCE_OUTPUT");
        check(fs.contains("STYLESHEET"), "declares field STYLESHEET");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
