/*
 * @test
 * @summary sun.security.pkcs11.Secmod.Module conformance: hierarchy and declared members via reflection.
 * @run main ModuleTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModuleTest {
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
        Class<?> c = load("sun.security.pkcs11.Secmod$Module");
        check(c.getName().equals("sun.security.pkcs11.Secmod$Module"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getConfiguration"), "declares getConfiguration");
        check(ms.contains("getLibraryName"), "declares getLibraryName");
        check(ms.contains("getProvider"), "declares getProvider");
        check(ms.contains("getTrust"), "declares getTrust");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hasInitializedProvider"), "declares hasInitializedProvider");
        check(ms.contains("initConfiguration"), "declares initConfiguration");
        check(ms.contains("newProvider"), "declares newProvider");
        check(ms.contains("setConfiguration"), "declares setConfiguration");
        check(ms.contains("setProvider"), "declares setProvider");
        check(ms.contains("setTrust"), "declares setTrust");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("commonName"), "declares field commonName");
        check(fs.contains("config"), "declares field config");
        check(fs.contains("libraryName"), "declares field libraryName");
        check(fs.contains("provider"), "declares field provider");
        check(fs.contains("slot"), "declares field slot");
        check(fs.contains("trust"), "declares field trust");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.String", "int", "int"), "declares ctor(java.lang.String,java.lang.String,java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
