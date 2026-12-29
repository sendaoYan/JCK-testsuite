/*
 * @test
 * @summary sun.security.pkcs11.wrapper.CK_TOKEN_INFO conformance: hierarchy and declared members via reflection.
 * @run main CK_TOKEN_INFOTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CK_TOKEN_INFOTest {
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
        Class<?> c = load("sun.security.pkcs11.wrapper.CK_TOKEN_INFO");
        check(c.getName().equals("sun.security.pkcs11.wrapper.CK_TOKEN_INFO"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("firmwareVersion"), "declares field firmwareVersion");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("hardwareVersion"), "declares field hardwareVersion");
        check(fs.contains("label"), "declares field label");
        check(fs.contains("manufacturerID"), "declares field manufacturerID");
        check(fs.contains("model"), "declares field model");
        check(fs.contains("serialNumber"), "declares field serialNumber");
        check(fs.contains("ulFreePrivateMemory"), "declares field ulFreePrivateMemory");
        check(fs.contains("ulFreePublicMemory"), "declares field ulFreePublicMemory");
        check(fs.contains("ulMaxPinLen"), "declares field ulMaxPinLen");
        check(fs.contains("ulMaxRwSessionCount"), "declares field ulMaxRwSessionCount");
        check(fs.contains("ulMaxSessionCount"), "declares field ulMaxSessionCount");
        check(fs.contains("ulMinPinLen"), "declares field ulMinPinLen");
        check(fs.contains("ulRwSessionCount"), "declares field ulRwSessionCount");
        check(fs.contains("ulSessionCount"), "declares field ulSessionCount");
        check(fs.contains("ulTotalPrivateMemory"), "declares field ulTotalPrivateMemory");
        check(fs.contains("ulTotalPublicMemory"), "declares field ulTotalPublicMemory");
        check(fs.contains("utcTime"), "declares field utcTime");
        check(hasCtor(c, "[C", "[C", "[C", "[C", "long", "long", "long", "long", "long", "long", "long", "long", "long", "long", "long", "sun.security.pkcs11.wrapper.CK_VERSION", "sun.security.pkcs11.wrapper.CK_VERSION", "[C"), "declares ctor([C,[C,[C,[C,long,long,long,long,long,long,long,long,long,long,long,sun.security.pkcs11.wrapper.CK_VERSION,sun.security.pkcs11.wrapper.CK_VERSION,[C)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
