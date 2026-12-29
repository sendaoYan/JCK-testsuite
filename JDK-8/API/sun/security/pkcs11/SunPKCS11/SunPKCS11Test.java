/*
 * @test
 * @summary sun.security.pkcs11.SunPKCS11 conformance: hierarchy and declared members via reflection.
 * @run main SunPKCS11Test
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SunPKCS11Test {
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
        Class<?> c = load("sun.security.pkcs11.SunPKCS11");
        check(c.getName().equals("sun.security.pkcs11.SunPKCS11"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.security.AuthProvider"), "superclass java.security.AuthProvider");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkNull"), "declares checkNull");
        check(ms.contains("createPoller"), "declares createPoller");
        check(ms.contains("d"), "declares d");
        check(ms.contains("destroyPoller"), "declares destroyPoller");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getCallbackHandler"), "declares getCallbackHandler");
        check(ms.contains("getDummyConfigName"), "declares getDummyConfigName");
        check(ms.contains("getToken"), "declares getToken");
        check(ms.contains("hasValidToken"), "declares hasValidToken");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("initToken"), "declares initToken");
        check(ms.contains("isLegacy"), "declares isLegacy");
        check(ms.contains("login"), "declares login");
        check(ms.contains("logout"), "declares logout");
        check(ms.contains("m"), "declares m");
        check(ms.contains("register"), "declares register");
        check(ms.contains("s"), "declares s");
        check(ms.contains("setCallbackHandler"), "declares setCallbackHandler");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("uninitToken"), "declares uninitToken");
        check(ms.contains("writeReplace"), "declares writeReplace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AGP"), "declares field AGP");
        check(fs.contains("CIP"), "declares field CIP");
        check(fs.contains("KA"), "declares field KA");
        check(fs.contains("KF"), "declares field KF");
        check(fs.contains("KG"), "declares field KG");
        check(fs.contains("KPG"), "declares field KPG");
        check(fs.contains("KS"), "declares field KS");
        check(fs.contains("LOCK_HANDLER"), "declares field LOCK_HANDLER");
        check(fs.contains("MAC"), "declares field MAC");
        check(fs.contains("MD"), "declares field MD");
        check(fs.contains("SIG"), "declares field SIG");
        check(fs.contains("SKF"), "declares field SKF");
        check(fs.contains("SR"), "declares field SR");
        check(fs.contains("config"), "declares field config");
        check(fs.contains("configName"), "declares field configName");
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("descriptors"), "declares field descriptors");
        check(fs.contains("dummyConfigId"), "declares field dummyConfigId");
        check(fs.contains("nssModule"), "declares field nssModule");
        check(fs.contains("nssUseSecmodTrust"), "declares field nssUseSecmodTrust");
        check(fs.contains("p11"), "declares field p11");
        check(fs.contains("pHandler"), "declares field pHandler");
        check(fs.contains("poller"), "declares field poller");
        check(fs.contains("removable"), "declares field removable");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("slotID"), "declares field slotID");
        check(fs.contains("token"), "declares field token");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.io.InputStream"), "declares ctor(java.io.InputStream)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.io.InputStream"), "declares ctor(java.lang.String,java.io.InputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
