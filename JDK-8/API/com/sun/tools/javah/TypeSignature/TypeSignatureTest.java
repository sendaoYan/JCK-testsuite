/*
 * @test
 * @summary com.sun.tools.javah.TypeSignature conformance: hierarchy and declared members via reflection.
 * @run main TypeSignatureTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeSignatureTest {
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
        Class<?> c = load("com.sun.tools.javah.TypeSignature");
        check(c.getName().equals("com.sun.tools.javah.TypeSignature"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dimensions"), "declares dimensions");
        check(ms.contains("getComponentType"), "declares getComponentType");
        check(ms.contains("getParamJVMSignature"), "declares getParamJVMSignature");
        check(ms.contains("getTypeSignature"), "declares getTypeSignature");
        check(ms.contains("qualifiedTypeName"), "declares qualifiedTypeName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SIG_ARRAY"), "declares field SIG_ARRAY");
        check(fs.contains("SIG_BOOLEAN"), "declares field SIG_BOOLEAN");
        check(fs.contains("SIG_BYTE"), "declares field SIG_BYTE");
        check(fs.contains("SIG_CHAR"), "declares field SIG_CHAR");
        check(fs.contains("SIG_CLASS"), "declares field SIG_CLASS");
        check(fs.contains("SIG_DOUBLE"), "declares field SIG_DOUBLE");
        check(fs.contains("SIG_FLOAT"), "declares field SIG_FLOAT");
        check(fs.contains("SIG_INT"), "declares field SIG_INT");
        check(fs.contains("SIG_LONG"), "declares field SIG_LONG");
        check(fs.contains("SIG_SHORT"), "declares field SIG_SHORT");
        check(fs.contains("SIG_VOID"), "declares field SIG_VOID");
        check(fs.contains("elems"), "declares field elems");
        check(hasCtor(c, "javax.lang.model.util.Elements"), "declares ctor(javax.lang.model.util.Elements)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
