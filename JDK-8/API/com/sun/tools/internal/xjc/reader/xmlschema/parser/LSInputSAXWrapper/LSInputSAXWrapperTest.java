/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.parser.LSInputSAXWrapper conformance: hierarchy and declared members via reflection.
 * @run main LSInputSAXWrapperTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LSInputSAXWrapperTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.parser.LSInputSAXWrapper");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.parser.LSInputSAXWrapper"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("org.w3c.dom.ls.LSInput"), "implements org.w3c.dom.ls.LSInput");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBaseURI"), "declares getBaseURI");
        check(ms.contains("getByteStream"), "declares getByteStream");
        check(ms.contains("getCertifiedText"), "declares getCertifiedText");
        check(ms.contains("getCharacterStream"), "declares getCharacterStream");
        check(ms.contains("getEncoding"), "declares getEncoding");
        check(ms.contains("getPublicId"), "declares getPublicId");
        check(ms.contains("getStringData"), "declares getStringData");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("setBaseURI"), "declares setBaseURI");
        check(ms.contains("setByteStream"), "declares setByteStream");
        check(ms.contains("setCertifiedText"), "declares setCertifiedText");
        check(ms.contains("setCharacterStream"), "declares setCharacterStream");
        check(ms.contains("setEncoding"), "declares setEncoding");
        check(ms.contains("setPublicId"), "declares setPublicId");
        check(ms.contains("setStringData"), "declares setStringData");
        check(ms.contains("setSystemId"), "declares setSystemId");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("core"), "declares field core");
        check(hasCtor(c, "org.xml.sax.InputSource"), "declares ctor(org.xml.sax.InputSource)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
