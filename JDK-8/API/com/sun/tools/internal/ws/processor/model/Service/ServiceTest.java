/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Service conformance: hierarchy and declared members via reflection.
 * @run main ServiceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ServiceTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Service");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Service"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addPort"), "declares addPort");
        check(ms.contains("getJavaInterface"), "declares getJavaInterface");
        check(ms.contains("getJavaIntf"), "declares getJavaIntf");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getPortByName"), "declares getPortByName");
        check(ms.contains("getPorts"), "declares getPorts");
        check(ms.contains("initializePortsByName"), "declares initializePortsByName");
        check(ms.contains("setJavaInterface"), "declares setJavaInterface");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setPorts"), "declares setPorts");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("javaInterface"), "declares field javaInterface");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("ports"), "declares field ports");
        check(fs.contains("portsByName"), "declares field portsByName");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaInterface", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaInterface,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
