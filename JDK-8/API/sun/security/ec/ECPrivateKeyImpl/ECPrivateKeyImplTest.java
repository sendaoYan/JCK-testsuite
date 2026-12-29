/*
 * @test
 * @summary sun.security.ec.ECPrivateKeyImpl conformance: hierarchy and declared members via reflection.
 * @run main ECPrivateKeyImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ECPrivateKeyImplTest {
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
        Class<?> c = load("sun.security.ec.ECPrivateKeyImpl");
        check(c.getName().equals("sun.security.ec.ECPrivateKeyImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.security.pkcs.PKCS8Key"), "superclass sun.security.pkcs.PKCS8Key");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.security.interfaces.ECPrivateKey"), "implements java.security.interfaces.ECPrivateKey");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAlgorithm"), "declares getAlgorithm");
        check(ms.contains("getArrayS"), "declares getArrayS");
        check(ms.contains("getParams"), "declares getParams");
        check(ms.contains("getS"), "declares getS");
        check(ms.contains("makeEncoding"), "declares makeEncoding");
        check(ms.contains("parseKeyBits"), "declares parseKeyBits");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("arrayS"), "declares field arrayS");
        check(fs.contains("params"), "declares field params");
        check(fs.contains("s"), "declares field s");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "[B"), "declares ctor([B)");
        check(hasCtor(c, "[B", "java.security.spec.ECParameterSpec"), "declares ctor([B,java.security.spec.ECParameterSpec)");
        check(hasCtor(c, "java.math.BigInteger", "java.security.spec.ECParameterSpec"), "declares ctor(java.math.BigInteger,java.security.spec.ECParameterSpec)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
