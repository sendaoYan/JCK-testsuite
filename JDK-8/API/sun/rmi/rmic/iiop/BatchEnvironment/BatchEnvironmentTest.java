/*
 * @test
 * @summary sun.rmi.rmic.iiop.BatchEnvironment conformance: hierarchy and declared members via reflection.
 * @run main BatchEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BatchEnvironmentTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.BatchEnvironment");
        check(c.getName().equals("sun.rmi.rmic.iiop.BatchEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.rmi.rmic.BatchEnvironment"), "superclass sun.rmi.rmic.BatchEnvironment");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.iiop.Constants"), "implements sun.rmi.rmic.iiop.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getParseNonConforming"), "declares getParseNonConforming");
        check(ms.contains("getStandardPackage"), "declares getStandardPackage");
        check(ms.contains("reset"), "declares reset");
        check(ms.contains("setParseNonConforming"), "declares setParseNonConforming");
        check(ms.contains("setStandardPackage"), "declares setStandardPackage");
        check(ms.contains("shutdown"), "declares shutdown");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allTypes"), "declares field allTypes");
        check(fs.contains("alreadyChecked"), "declares field alreadyChecked");
        check(fs.contains("classPathLoader"), "declares field classPathLoader");
        check(fs.contains("contextStack"), "declares field contextStack");
        check(fs.contains("defCorbaObject"), "declares field defCorbaObject");
        check(fs.contains("defError"), "declares field defError");
        check(fs.contains("defException"), "declares field defException");
        check(fs.contains("defExternalizable"), "declares field defExternalizable");
        check(fs.contains("defIDLEntity"), "declares field defIDLEntity");
        check(fs.contains("defRemote"), "declares field defRemote");
        check(fs.contains("defRemoteException"), "declares field defRemoteException");
        check(fs.contains("defRuntimeException"), "declares field defRuntimeException");
        check(fs.contains("defSerializable"), "declares field defSerializable");
        check(fs.contains("defThrowable"), "declares field defThrowable");
        check(fs.contains("defValueBase"), "declares field defValueBase");
        check(fs.contains("invalidTypes"), "declares field invalidTypes");
        check(fs.contains("loader"), "declares field loader");
        check(fs.contains("modulesContext"), "declares field modulesContext");
        check(fs.contains("nameContexts"), "declares field nameContexts");
        check(fs.contains("namesCache"), "declares field namesCache");
        check(fs.contains("parseNonConforming"), "declares field parseNonConforming");
        check(fs.contains("standardPackage"), "declares field standardPackage");
        check(fs.contains("typeException"), "declares field typeException");
        check(fs.contains("typeIOException"), "declares field typeIOException");
        check(fs.contains("typeRemoteException"), "declares field typeRemoteException");
        check(fs.contains("typeThrowable"), "declares field typeThrowable");
        check(hasCtor(c, "java.io.OutputStream", "sun.tools.java.ClassPath", "sun.rmi.rmic.Main"), "declares ctor(java.io.OutputStream,sun.tools.java.ClassPath,sun.rmi.rmic.Main)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
