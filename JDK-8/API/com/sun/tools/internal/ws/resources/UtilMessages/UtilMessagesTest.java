/*
 * @test
 * @summary com.sun.tools.internal.ws.resources.UtilMessages conformance: hierarchy and declared members via reflection.
 * @run main UtilMessagesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UtilMessagesTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.resources.UtilMessages");
        check(c.getName().equals("com.sun.tools.internal.ws.resources.UtilMessages"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("HOLDER_VALUEFIELD_NOT_FOUND"), "declares HOLDER_VALUEFIELD_NOT_FOUND");
        check(ms.contains("NULL_NAMESPACE_FOUND"), "declares NULL_NAMESPACE_FOUND");
        check(ms.contains("SAX_2_DOM_NOTSUPPORTED_CREATEELEMENT"), "declares SAX_2_DOM_NOTSUPPORTED_CREATEELEMENT");
        check(ms.contains("localizableHOLDER_VALUEFIELD_NOT_FOUND"), "declares localizableHOLDER_VALUEFIELD_NOT_FOUND");
        check(ms.contains("localizableNULL_NAMESPACE_FOUND"), "declares localizableNULL_NAMESPACE_FOUND");
        check(ms.contains("localizableSAX_2_DOM_NOTSUPPORTED_CREATEELEMENT"), "declares localizableSAX_2_DOM_NOTSUPPORTED_CREATEELEMENT");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("messageFactory"), "declares field messageFactory");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
