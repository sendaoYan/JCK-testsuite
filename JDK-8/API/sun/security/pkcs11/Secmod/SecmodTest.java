/*
 * @test
 * @summary sun.security.pkcs11.Secmod conformance: hierarchy and declared members via reflection.
 * @run main SecmodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SecmodTest {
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
        Class<?> c = load("sun.security.pkcs11.Secmod");
        check(c.getName().equals("sun.security.pkcs11.Secmod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fetchVersions"), "declares fetchVersions");
        check(ms.contains("getConfigDir"), "declares getConfigDir");
        check(ms.contains("getDigest"), "declares getDigest");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getLibDir"), "declares getLibDir");
        check(ms.contains("getModule"), "declares getModule");
        check(ms.contains("getModuleTrust"), "declares getModuleTrust");
        check(ms.contains("getModules"), "declares getModules");
        check(ms.contains("getTrust"), "declares getTrust");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isLoaded"), "declares isLoaded");
        check(ms.contains("isTrusted"), "declares isTrusted");
        check(ms.contains("nssGetLibraryHandle"), "declares nssGetLibraryHandle");
        check(ms.contains("nssGetModuleList"), "declares nssGetModuleList");
        check(ms.contains("nssInitialize"), "declares nssInitialize");
        check(ms.contains("nssLoadLibrary"), "declares nssLoadLibrary");
        check(ms.contains("nssVersionCheck"), "declares nssVersionCheck");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("FIPS_SLOT_ID"), "declares field FIPS_SLOT_ID");
        check(fs.contains("INSTANCE"), "declares field INSTANCE");
        check(fs.contains("NETSCAPE_SLOT_ID"), "declares field NETSCAPE_SLOT_ID");
        check(fs.contains("NSS_LIB_NAME"), "declares field NSS_LIB_NAME");
        check(fs.contains("PRIVATE_KEY_SLOT_ID"), "declares field PRIVATE_KEY_SLOT_ID");
        check(fs.contains("SOFTTOKEN_LIB_NAME"), "declares field SOFTTOKEN_LIB_NAME");
        check(fs.contains("TEMPLATE_CRYPTO"), "declares field TEMPLATE_CRYPTO");
        check(fs.contains("TEMPLATE_EXTERNAL"), "declares field TEMPLATE_EXTERNAL");
        check(fs.contains("TEMPLATE_FIPS"), "declares field TEMPLATE_FIPS");
        check(fs.contains("TEMPLATE_KEYSTORE"), "declares field TEMPLATE_KEYSTORE");
        check(fs.contains("TEMPLATE_TRUSTANCHOR"), "declares field TEMPLATE_TRUSTANCHOR");
        check(fs.contains("TRUST_LIB_NAME"), "declares field TRUST_LIB_NAME");
        check(fs.contains("configDir"), "declares field configDir");
        check(fs.contains("modules"), "declares field modules");
        check(fs.contains("nssHandle"), "declares field nssHandle");
        check(fs.contains("nssLibDir"), "declares field nssLibDir");
        check(fs.contains("supported"), "declares field supported");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
