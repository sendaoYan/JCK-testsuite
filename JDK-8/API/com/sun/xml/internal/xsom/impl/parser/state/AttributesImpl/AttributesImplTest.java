/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.state.AttributesImpl conformance: hierarchy and declared members via reflection.
 * @run main AttributesImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttributesImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.state.AttributesImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.state.AttributesImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("org.xml.sax.Attributes"), "implements org.xml.sax.Attributes");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttribute"), "declares addAttribute");
        check(ms.contains("badIndex"), "declares badIndex");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("ensureCapacity"), "declares ensureCapacity");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLocalName"), "declares getLocalName");
        check(ms.contains("getQName"), "declares getQName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getURI"), "declares getURI");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("removeAttribute"), "declares removeAttribute");
        check(ms.contains("setAttribute"), "declares setAttribute");
        check(ms.contains("setAttributes"), "declares setAttributes");
        check(ms.contains("setLocalName"), "declares setLocalName");
        check(ms.contains("setQName"), "declares setQName");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setURI"), "declares setURI");
        check(ms.contains("setValue"), "declares setValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("data"), "declares field data");
        check(fs.contains("length"), "declares field length");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "org.xml.sax.Attributes"), "declares ctor(org.xml.sax.Attributes)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
