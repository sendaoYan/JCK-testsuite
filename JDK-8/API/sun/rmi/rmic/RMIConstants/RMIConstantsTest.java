/*
 * @test
 * @summary sun.rmi.rmic.RMIConstants conformance: hierarchy and declared members via reflection.
 * @run main RMIConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RMIConstantsTest {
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
        Class<?> c = load("sun.rmi.rmic.RMIConstants");
        check(c.getName().equals("sun.rmi.rmic.RMIConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Constants"), "implements sun.rmi.rmic.Constants");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INTERFACE_HASH_STUB_VERSION"), "declares field INTERFACE_HASH_STUB_VERSION");
        check(fs.contains("STUB_SERIAL_VERSION_UID"), "declares field STUB_SERIAL_VERSION_UID");
        check(fs.contains("STUB_VERSION_1_1"), "declares field STUB_VERSION_1_1");
        check(fs.contains("STUB_VERSION_1_2"), "declares field STUB_VERSION_1_2");
        check(fs.contains("STUB_VERSION_FAT"), "declares field STUB_VERSION_FAT");
        check(fs.contains("idMarshalException"), "declares field idMarshalException");
        check(fs.contains("idOperation"), "declares field idOperation");
        check(fs.contains("idRemoteCall"), "declares field idRemoteCall");
        check(fs.contains("idRemoteObject"), "declares field idRemoteObject");
        check(fs.contains("idRemoteRef"), "declares field idRemoteRef");
        check(fs.contains("idRemoteStub"), "declares field idRemoteStub");
        check(fs.contains("idSkeleton"), "declares field idSkeleton");
        check(fs.contains("idSkeletonMismatchException"), "declares field idSkeletonMismatchException");
        check(fs.contains("idUnexpectedException"), "declares field idUnexpectedException");
        check(fs.contains("idUnmarshalException"), "declares field idUnmarshalException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
