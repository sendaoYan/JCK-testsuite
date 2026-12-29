/*
 * @test
 * @summary com.sun.codemodel.internal.JCodeModel conformance: hierarchy and declared members via reflection.
 * @run main JCodeModelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JCodeModelTest {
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
        Class<?> c = load("com.sun.codemodel.internal.JCodeModel");
        check(c.getName().equals("com.sun.codemodel.internal.JCodeModel"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("_class"), "declares _class");
        check(ms.contains("_getClass"), "declares _getClass");
        check(ms.contains("_package"), "declares _package");
        check(ms.contains("_ref"), "declares _ref");
        check(ms.contains("anonymousClass"), "declares anonymousClass");
        check(ms.contains("build"), "declares build");
        check(ms.contains("countArtifacts"), "declares countArtifacts");
        check(ms.contains("directClass"), "declares directClass");
        check(ms.contains("getFileSystemCaseSensitivity"), "declares getFileSystemCaseSensitivity");
        check(ms.contains("newAnonymousClass"), "declares newAnonymousClass");
        check(ms.contains("packages"), "declares packages");
        check(ms.contains("parseType"), "declares parseType");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("rootPackage"), "declares rootPackage");
        check(ms.contains("wildcard"), "declares wildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("boxToPrimitive"), "declares field boxToPrimitive");
        check(fs.contains("isCaseSensitiveFileSystem"), "declares field isCaseSensitiveFileSystem");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("primitiveToBox"), "declares field primitiveToBox");
        check(fs.contains("refClasses"), "declares field refClasses");
        check(fs.contains("wildcard"), "declares field wildcard");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
