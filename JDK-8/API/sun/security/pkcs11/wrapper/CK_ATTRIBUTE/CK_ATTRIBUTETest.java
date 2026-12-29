/*
 * @test
 * @summary sun.security.pkcs11.wrapper.CK_ATTRIBUTE conformance: hierarchy and declared members via reflection.
 * @run main CK_ATTRIBUTETest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CK_ATTRIBUTETest {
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
        Class<?> c = load("sun.security.pkcs11.wrapper.CK_ATTRIBUTE");
        check(c.getName().equals("sun.security.pkcs11.wrapper.CK_ATTRIBUTE"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBigInteger"), "declares getBigInteger");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("getByteArray"), "declares getByteArray");
        check(ms.contains("getCharArray"), "declares getCharArray");
        check(ms.contains("getLong"), "declares getLong");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DECRYPT_NULL"), "declares field DECRYPT_NULL");
        check(fs.contains("DECRYPT_TRUE"), "declares field DECRYPT_TRUE");
        check(fs.contains("DERIVE_TRUE"), "declares field DERIVE_TRUE");
        check(fs.contains("ENCRYPT_NULL"), "declares field ENCRYPT_NULL");
        check(fs.contains("ENCRYPT_TRUE"), "declares field ENCRYPT_TRUE");
        check(fs.contains("EXTRACTABLE_TRUE"), "declares field EXTRACTABLE_TRUE");
        check(fs.contains("SENSITIVE_FALSE"), "declares field SENSITIVE_FALSE");
        check(fs.contains("SIGN_RECOVER_TRUE"), "declares field SIGN_RECOVER_TRUE");
        check(fs.contains("SIGN_TRUE"), "declares field SIGN_TRUE");
        check(fs.contains("TOKEN_FALSE"), "declares field TOKEN_FALSE");
        check(fs.contains("UNWRAP_NULL"), "declares field UNWRAP_NULL");
        check(fs.contains("UNWRAP_TRUE"), "declares field UNWRAP_TRUE");
        check(fs.contains("VERIFY_RECOVER_TRUE"), "declares field VERIFY_RECOVER_TRUE");
        check(fs.contains("VERIFY_TRUE"), "declares field VERIFY_TRUE");
        check(fs.contains("WRAP_NULL"), "declares field WRAP_NULL");
        check(fs.contains("WRAP_TRUE"), "declares field WRAP_TRUE");
        check(fs.contains("pValue"), "declares field pValue");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "long"), "declares ctor(long)");
        check(hasCtor(c, "long", "boolean"), "declares ctor(long,boolean)");
        check(hasCtor(c, "long", "java.lang.Object"), "declares ctor(long,java.lang.Object)");
        check(hasCtor(c, "long", "java.math.BigInteger"), "declares ctor(long,java.math.BigInteger)");
        check(hasCtor(c, "long", "long"), "declares ctor(long,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
