/*
 * @test
 * @summary sun.tools.tree.UplevelReference conformance: hierarchy and declared members via reflection.
 * @run main UplevelReferenceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UplevelReferenceTest {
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
        Class<?> c = load("sun.tools.tree.UplevelReference");
        check(c.getName().equals("sun.tools.tree.UplevelReference"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("codeArguments"), "declares codeArguments");
        check(ms.contains("codeInitialization"), "declares codeInitialization");
        check(ms.contains("getClient"), "declares getClient");
        check(ms.contains("getLocalArgument"), "declares getLocalArgument");
        check(ms.contains("getLocalField"), "declares getLocalField");
        check(ms.contains("getNext"), "declares getNext");
        check(ms.contains("getTarget"), "declares getTarget");
        check(ms.contains("insertInto"), "declares insertInto");
        check(ms.contains("isClientOuterField"), "declares isClientOuterField");
        check(ms.contains("isEarlierThan"), "declares isEarlierThan");
        check(ms.contains("localArgumentAvailable"), "declares localArgumentAvailable");
        check(ms.contains("makeFieldReference"), "declares makeFieldReference");
        check(ms.contains("makeLocalField"), "declares makeLocalField");
        check(ms.contains("makeLocalReference"), "declares makeLocalReference");
        check(ms.contains("noteReference"), "declares noteReference");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("willCodeArguments"), "declares willCodeArguments");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("client"), "declares field client");
        check(fs.contains("localArgument"), "declares field localArgument");
        check(fs.contains("localField"), "declares field localField");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("target"), "declares field target");
        check(hasCtor(c, "sun.tools.java.ClassDefinition", "sun.tools.tree.LocalMember"), "declares ctor(sun.tools.java.ClassDefinition,sun.tools.tree.LocalMember)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
