/*
 * @test
 * @summary sun.rmi.rmic.newrmic.BatchEnvironment conformance: hierarchy and declared members via reflection.
 * @run main BatchEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BatchEnvironmentTest {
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
        Class<?> c = load("sun.rmi.rmic.newrmic.BatchEnvironment");
        check(c.getName().equals("sun.rmi.rmic.newrmic.BatchEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addGeneratedFile"), "declares addGeneratedFile");
        check(ms.contains("docException"), "declares docException");
        check(ms.contains("docRemote"), "declares docRemote");
        check(ms.contains("docRemoteException"), "declares docRemoteException");
        check(ms.contains("docRuntimeException"), "declares docRuntimeException");
        check(ms.contains("error"), "declares error");
        check(ms.contains("generatedFiles"), "declares generatedFiles");
        check(ms.contains("output"), "declares output");
        check(ms.contains("rootDoc"), "declares rootDoc");
        check(ms.contains("setVerbose"), "declares setVerbose");
        check(ms.contains("verbose"), "declares verbose");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("docException"), "declares field docException");
        check(fs.contains("docRemote"), "declares field docRemote");
        check(fs.contains("docRemoteException"), "declares field docRemoteException");
        check(fs.contains("docRuntimeException"), "declares field docRuntimeException");
        check(fs.contains("generatedFiles"), "declares field generatedFiles");
        check(fs.contains("rootDoc"), "declares field rootDoc");
        check(fs.contains("verbose"), "declares field verbose");
        check(hasCtor(c, "com.sun.javadoc.RootDoc"), "declares ctor(com.sun.javadoc.RootDoc)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
