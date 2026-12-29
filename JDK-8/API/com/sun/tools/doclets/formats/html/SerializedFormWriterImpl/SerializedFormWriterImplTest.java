/*
 * @test
 * @summary com.sun.tools.doclets.formats.html.SerializedFormWriterImpl conformance: hierarchy and declared members via reflection.
 * @run main SerializedFormWriterImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SerializedFormWriterImplTest {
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
        Class<?> c = load("com.sun.tools.doclets.formats.html.SerializedFormWriterImpl");
        check(c.getName().equals("com.sun.tools.doclets.formats.html.SerializedFormWriterImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.doclets.formats.html.SubWriterHolderWriter"), "superclass com.sun.tools.doclets.formats.html.SubWriterHolderWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.doclets.internal.toolkit.SerializedFormWriter"), "implements com.sun.tools.doclets.internal.toolkit.SerializedFormWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFooter"), "declares addFooter");
        check(ms.contains("addSerialUIDInfo"), "declares addSerialUIDInfo");
        check(ms.contains("getClassContentHeader"), "declares getClassContentHeader");
        check(ms.contains("getClassHeader"), "declares getClassHeader");
        check(ms.contains("getClassSerializedHeader"), "declares getClassSerializedHeader");
        check(ms.contains("getHeader"), "declares getHeader");
        check(ms.contains("getPackageHeader"), "declares getPackageHeader");
        check(ms.contains("getPackageSerializedHeader"), "declares getPackageSerializedHeader");
        check(ms.contains("getSerialFieldWriter"), "declares getSerialFieldWriter");
        check(ms.contains("getSerialMethodWriter"), "declares getSerialMethodWriter");
        check(ms.contains("getSerialUIDInfoHeader"), "declares getSerialUIDInfoHeader");
        check(ms.contains("getSerializedContent"), "declares getSerializedContent");
        check(ms.contains("getSerializedSummariesHeader"), "declares getSerializedSummariesHeader");
        check(ms.contains("printDocument"), "declares printDocument");
        check(hasCtor(c, "com.sun.tools.doclets.formats.html.ConfigurationImpl"), "declares ctor(com.sun.tools.doclets.formats.html.ConfigurationImpl)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
