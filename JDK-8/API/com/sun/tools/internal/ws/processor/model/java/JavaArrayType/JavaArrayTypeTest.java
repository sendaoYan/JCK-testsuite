/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaArrayType conformance: hierarchy and declared members via reflection.
 * @run main JavaArrayTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaArrayTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaArrayType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaArrayType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaType"), "superclass com.sun.tools.internal.ws.processor.model.java.JavaType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getSOAPArrayHolderName"), "declares getSOAPArrayHolderName");
        check(ms.contains("setElementName"), "declares setElementName");
        check(ms.contains("setElementType"), "declares setElementType");
        check(ms.contains("setSOAPArrayHolderName"), "declares setSOAPArrayHolderName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("elementName"), "declares field elementName");
        check(fs.contains("elementType"), "declares field elementType");
        check(fs.contains("soapArrayHolderName"), "declares field soapArrayHolderName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "com.sun.tools.internal.ws.processor.model.java.JavaType"), "declares ctor(java.lang.String,java.lang.String,com.sun.tools.internal.ws.processor.model.java.JavaType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
