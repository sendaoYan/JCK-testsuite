/*
 * @test
 * @summary com.sun.tools.jdi.GenericListeningConnector conformance: hierarchy and declared members via reflection.
 * @run main GenericListeningConnectorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenericListeningConnectorTest {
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
        Class<?> c = load("com.sun.tools.jdi.GenericListeningConnector");
        check(c.getName().equals("com.sun.tools.jdi.GenericListeningConnector"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.ConnectorImpl"), "superclass com.sun.tools.jdi.ConnectorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.connect.ListeningConnector"), "implements com.sun.jdi.connect.ListeningConnector");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("create"), "declares create");
        check(ms.contains("description"), "declares description");
        check(ms.contains("name"), "declares name");
        check(ms.contains("startListening"), "declares startListening");
        check(ms.contains("stopListening"), "declares stopListening");
        check(ms.contains("supportsMultipleConnections"), "declares supportsMultipleConnections");
        check(ms.contains("transport"), "declares transport");
        check(ms.contains("updateArgumentMapIfRequired"), "declares updateArgumentMapIfRequired");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARG_ADDRESS"), "declares field ARG_ADDRESS");
        check(fs.contains("ARG_TIMEOUT"), "declares field ARG_TIMEOUT");
        check(fs.contains("listenMap"), "declares field listenMap");
        check(fs.contains("transport"), "declares field transport");
        check(fs.contains("transportService"), "declares field transportService");
        check(hasCtor(c, "com.sun.jdi.connect.spi.TransportService"), "declares ctor(com.sun.jdi.connect.spi.TransportService)");
        check(hasCtor(c, "com.sun.jdi.connect.spi.TransportService", "boolean"), "declares ctor(com.sun.jdi.connect.spi.TransportService,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
