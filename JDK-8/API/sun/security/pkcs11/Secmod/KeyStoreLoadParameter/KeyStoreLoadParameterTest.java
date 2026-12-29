/*
 * @test
 * @summary sun.security.pkcs11.Secmod.KeyStoreLoadParameter conformance: hierarchy and declared members via reflection.
 * @run main KeyStoreLoadParameterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KeyStoreLoadParameterTest {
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
        Class<?> c = load("sun.security.pkcs11.Secmod$KeyStoreLoadParameter");
        check(c.getName().equals("sun.security.pkcs11.Secmod$KeyStoreLoadParameter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.security.KeyStore$LoadStoreParameter"), "implements java.security.KeyStore$LoadStoreParameter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getProtectionParameter"), "declares getProtectionParameter");
        check(ms.contains("getTrustType"), "declares getTrustType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("protection"), "declares field protection");
        check(fs.contains("trustType"), "declares field trustType");
        check(hasCtor(c, "sun.security.pkcs11.Secmod$TrustType", "[C"), "declares ctor(sun.security.pkcs11.Secmod$TrustType,[C)");
        check(hasCtor(c, "sun.security.pkcs11.Secmod$TrustType", "java.security.KeyStore$ProtectionParameter"), "declares ctor(sun.security.pkcs11.Secmod$TrustType,java.security.KeyStore$ProtectionParameter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
