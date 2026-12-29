/*
 * @test
 * @summary com.sun.tools.javac.code.Type.DelegatedType conformance: hierarchy and declared members via reflection.
 * @run main DelegatedTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DelegatedTypeTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Type$DelegatedType");
        check(c.getName().equals("com.sun.tools.javac.code.Type$DelegatedType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.code.Type"), "superclass com.sun.tools.javac.code.Type");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allparams"), "declares allparams");
        check(ms.contains("getEnclosingType"), "declares getEnclosingType");
        check(ms.contains("getParameterTypes"), "declares getParameterTypes");
        check(ms.contains("getReceiverType"), "declares getReceiverType");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getTag"), "declares getTag");
        check(ms.contains("getThrownTypes"), "declares getThrownTypes");
        check(ms.contains("getTypeArguments"), "declares getTypeArguments");
        check(ms.contains("getUpperBound"), "declares getUpperBound");
        check(ms.contains("isErroneous"), "declares isErroneous");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("qtype"), "declares field qtype");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "com.sun.tools.javac.code.TypeTag", "com.sun.tools.javac.code.Type"), "declares ctor(com.sun.tools.javac.code.TypeTag,com.sun.tools.javac.code.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
