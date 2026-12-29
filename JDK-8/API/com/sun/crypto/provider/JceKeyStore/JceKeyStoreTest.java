/*
 * @test
 * @summary com.sun.crypto.provider.JceKeyStore conformance: hierarchy and declared members via reflection.
 * @run main JceKeyStoreTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JceKeyStoreTest {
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
        Class<?> c = load("com.sun.crypto.provider.JceKeyStore");
        check(c.getName().equals("com.sun.crypto.provider.JceKeyStore"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.security.KeyStoreSpi"), "superclass java.security.KeyStoreSpi");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("engineAliases"), "declares engineAliases");
        check(ms.contains("engineContainsAlias"), "declares engineContainsAlias");
        check(ms.contains("engineDeleteEntry"), "declares engineDeleteEntry");
        check(ms.contains("engineGetCertificate"), "declares engineGetCertificate");
        check(ms.contains("engineGetCertificateAlias"), "declares engineGetCertificateAlias");
        check(ms.contains("engineGetCertificateChain"), "declares engineGetCertificateChain");
        check(ms.contains("engineGetCreationDate"), "declares engineGetCreationDate");
        check(ms.contains("engineGetKey"), "declares engineGetKey");
        check(ms.contains("engineIsCertificateEntry"), "declares engineIsCertificateEntry");
        check(ms.contains("engineIsKeyEntry"), "declares engineIsKeyEntry");
        check(ms.contains("engineLoad"), "declares engineLoad");
        check(ms.contains("engineSetCertificateEntry"), "declares engineSetCertificateEntry");
        check(ms.contains("engineSetKeyEntry"), "declares engineSetKeyEntry");
        check(ms.contains("engineSize"), "declares engineSize");
        check(ms.contains("engineStore"), "declares engineStore");
        check(ms.contains("getPreKeyedHash"), "declares getPreKeyedHash");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JCEKS_MAGIC"), "declares field JCEKS_MAGIC");
        check(fs.contains("JKS_MAGIC"), "declares field JKS_MAGIC");
        check(fs.contains("VERSION_1"), "declares field VERSION_1");
        check(fs.contains("VERSION_2"), "declares field VERSION_2");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("entries"), "declares field entries");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
