/*
 * @test
 * @summary sun.jvmstat.monitor.HostIdentifier conformance: hierarchy and declared members via reflection.
 * @run main HostIdentifierTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HostIdentifierTest {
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
        Class<?> c = load("sun.jvmstat.monitor.HostIdentifier");
        check(c.getName().equals("sun.jvmstat.monitor.HostIdentifier"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canonicalize"), "declares canonicalize");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getFragment"), "declares getFragment");
        check(ms.contains("getHost"), "declares getHost");
        check(ms.contains("getMode"), "declares getMode");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("getPort"), "declares getPort");
        check(ms.contains("getQuery"), "declares getQuery");
        check(ms.contains("getScheme"), "declares getScheme");
        check(ms.contains("getSchemeSpecificPart"), "declares getSchemeSpecificPart");
        check(ms.contains("getURI"), "declares getURI");
        check(ms.contains("getUserInfo"), "declares getUserInfo");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("uri"), "declares field uri");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "java.lang.String", "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String)");
        check(hasCtor(c, "sun.jvmstat.monitor.VmIdentifier"), "declares ctor(sun.jvmstat.monitor.VmIdentifier)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
