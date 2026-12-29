/*
 * @test
 * @summary sun.security.pkcs11.wrapper.CK_MECHANISM conformance: hierarchy and declared members via reflection.
 * @run main CK_MECHANISMTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CK_MECHANISMTest {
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
        Class<?> c = load("sun.security.pkcs11.wrapper.CK_MECHANISM");
        check(c.getName().equals("sun.security.pkcs11.wrapper.CK_MECHANISM"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("freeHandle"), "declares freeHandle");
        check(ms.contains("init"), "declares init");
        check(ms.contains("setParameter"), "declares setParameter");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("mechanism"), "declares field mechanism");
        check(fs.contains("pHandle"), "declares field pHandle");
        check(fs.contains("pParameter"), "declares field pParameter");
        check(hasCtor(c, "long"), "declares ctor(long)");
        check(hasCtor(c, "long", "[B"), "declares ctor(long,[B)");
        check(hasCtor(c, "long", "java.lang.Long"), "declares ctor(long,java.lang.Long)");
        check(hasCtor(c, "long", "java.math.BigInteger"), "declares ctor(long,java.math.BigInteger)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_AES_CTR_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_AES_CTR_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_CCM_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_CCM_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_ECDH1_DERIVE_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_ECDH1_DERIVE_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_GCM_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_GCM_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_SSL3_KEY_MAT_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_SSL3_KEY_MAT_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_SSL3_MASTER_KEY_DERIVE_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_SSL3_MASTER_KEY_DERIVE_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_TLS12_KEY_MAT_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_TLS12_KEY_MAT_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_TLS12_MASTER_KEY_DERIVE_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_TLS12_MASTER_KEY_DERIVE_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_TLS_MAC_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_TLS_MAC_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_TLS_PRF_PARAMS"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_TLS_PRF_PARAMS)");
        check(hasCtor(c, "long", "sun.security.pkcs11.wrapper.CK_VERSION"), "declares ctor(long,sun.security.pkcs11.wrapper.CK_VERSION)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
