/*
 * @test
 * @summary sun.security.pkcs11.P11TlsMasterSecretGenerator conformance: hierarchy and declared members via reflection.
 * @run main P11TlsMasterSecretGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class P11TlsMasterSecretGeneratorTest {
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
        Class<?> c = load("sun.security.pkcs11.P11TlsMasterSecretGenerator");
        check(c.getName().equals("sun.security.pkcs11.P11TlsMasterSecretGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.crypto.KeyGeneratorSpi"), "superclass javax.crypto.KeyGeneratorSpi");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("engineGenerateKey"), "declares engineGenerateKey");
        check(ms.contains("engineInit"), "declares engineInit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MSG"), "declares field MSG");
        check(fs.contains("algorithm"), "declares field algorithm");
        check(fs.contains("mechanism"), "declares field mechanism");
        check(fs.contains("p11Key"), "declares field p11Key");
        check(fs.contains("spec"), "declares field spec");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("version"), "declares field version");
        check(hasCtor(c, "sun.security.pkcs11.Token", "java.lang.String", "long"), "declares ctor(sun.security.pkcs11.Token,java.lang.String,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
