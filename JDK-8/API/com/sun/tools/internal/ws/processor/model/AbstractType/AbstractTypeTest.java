/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.AbstractType conformance: hierarchy and declared members via reflection.
 * @run main AbstractTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.AbstractType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.AbstractType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getJavaType"), "declares getJavaType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getProperties"), "declares getProperties");
        check(ms.contains("getPropertiesMap"), "declares getPropertiesMap");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("getVersion"), "declares getVersion");
        check(ms.contains("isLiteralType"), "declares isLiteralType");
        check(ms.contains("isNillable"), "declares isNillable");
        check(ms.contains("isSOAPType"), "declares isSOAPType");
        check(ms.contains("removeProperty"), "declares removeProperty");
        check(ms.contains("setJavaType"), "declares setJavaType");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setPropertiesMap"), "declares setPropertiesMap");
        check(ms.contains("setProperty"), "declares setProperty");
        check(ms.contains("setVersion"), "declares setVersion");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("javaType"), "declares field javaType");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("properties"), "declares field properties");
        check(fs.contains("version"), "declares field version");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "javax.xml.namespace.QName"), "declares ctor(javax.xml.namespace.QName)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaType"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaType)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaType", "java.lang.String"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaType,java.lang.String)");
        check(hasCtor(c, "javax.xml.namespace.QName", "java.lang.String"), "declares ctor(javax.xml.namespace.QName,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
