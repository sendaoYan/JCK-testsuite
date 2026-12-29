/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.jaxb.JAXBType conformance: hierarchy and declared members via reflection.
 * @run main JAXBTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXBTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.jaxb.JAXBType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.jaxb.JAXBType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.AbstractType"), "superclass com.sun.tools.internal.ws.processor.model.AbstractType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getJaxbMapping"), "declares getJaxbMapping");
        check(ms.contains("getJaxbModel"), "declares getJaxbModel");
        check(ms.contains("getWrapperChildren"), "declares getWrapperChildren");
        check(ms.contains("hasWrapperChildren"), "declares hasWrapperChildren");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isLiteralType"), "declares isLiteralType");
        check(ms.contains("isUnwrappable"), "declares isUnwrappable");
        check(ms.contains("isUnwrapped"), "declares isUnwrapped");
        check(ms.contains("setJaxbMapping"), "declares setJaxbMapping");
        check(ms.contains("setJaxbModel"), "declares setJaxbModel");
        check(ms.contains("setUnwrapped"), "declares setUnwrapped");
        check(ms.contains("setWrapperChildren"), "declares setWrapperChildren");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("jaxbMapping"), "declares field jaxbMapping");
        check(fs.contains("jaxbModel"), "declares field jaxbModel");
        check(fs.contains("unwrapped"), "declares field unwrapped");
        check(fs.contains("wrapperChildren"), "declares field wrapperChildren");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.jaxb.JAXBType"), "declares ctor(com.sun.tools.internal.ws.processor.model.jaxb.JAXBType)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaType"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaType)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaType", "com.sun.tools.internal.ws.processor.model.jaxb.JAXBMapping", "com.sun.tools.internal.ws.processor.model.jaxb.JAXBModel"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaType,com.sun.tools.internal.ws.processor.model.jaxb.JAXBMapping,com.sun.tools.internal.ws.processor.model.jaxb.JAXBModel)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
