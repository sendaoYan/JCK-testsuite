/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Fault conformance: hierarchy and declared members via reflection.
 * @run main FaultTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FaultTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Fault");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Fault"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getAllFaults"), "declares getAllFaults");
        check(ms.contains("getAllFaultsSet"), "declares getAllFaultsSet");
        check(ms.contains("getBlock"), "declares getBlock");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getExceptionClass"), "declares getExceptionClass");
        check(ms.contains("getJavaException"), "declares getJavaException");
        check(ms.contains("getJavaMemberName"), "declares getJavaMemberName");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSubfaults"), "declares getSubfaults");
        check(ms.contains("getSubfaultsSet"), "declares getSubfaultsSet");
        check(ms.contains("getWsdlFaultName"), "declares getWsdlFaultName");
        check(ms.contains("isWsdlException"), "declares isWsdlException");
        check(ms.contains("setBlock"), "declares setBlock");
        check(ms.contains("setElementName"), "declares setElementName");
        check(ms.contains("setExceptionClass"), "declares setExceptionClass");
        check(ms.contains("setJavaException"), "declares setJavaException");
        check(ms.contains("setJavaMemberName"), "declares setJavaMemberName");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setSubfaultsSet"), "declares setSubfaultsSet");
        check(ms.contains("setWsdlException"), "declares setWsdlException");
        check(ms.contains("setWsdlFaultName"), "declares setWsdlFaultName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("block"), "declares field block");
        check(fs.contains("elementName"), "declares field elementName");
        check(fs.contains("exceptionClass"), "declares field exceptionClass");
        check(fs.contains("javaException"), "declares field javaException");
        check(fs.contains("javaMemberName"), "declares field javaMemberName");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("subfaults"), "declares field subfaults");
        check(fs.contains("wsdlException"), "declares field wsdlException");
        check(fs.contains("wsdlFaultName"), "declares field wsdlFaultName");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(java.lang.String,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
