/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.AsyncOperation conformance: hierarchy and declared members via reflection.
 * @run main AsyncOperationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AsyncOperationTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.AsyncOperation");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.AsyncOperation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.Operation"), "superclass com.sun.tools.internal.ws.processor.model.Operation");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAsyncType"), "declares getAsyncType");
        check(ms.contains("getCallBackType"), "declares getCallBackType");
        check(ms.contains("getJavaMethodName"), "declares getJavaMethodName");
        check(ms.contains("getNormalOperation"), "declares getNormalOperation");
        check(ms.contains("getResponseBeanJavaType"), "declares getResponseBeanJavaType");
        check(ms.contains("getResponseBeanType"), "declares getResponseBeanType");
        check(ms.contains("isAsync"), "declares isAsync");
        check(ms.contains("setAsyncType"), "declares setAsyncType");
        check(ms.contains("setNormalOperation"), "declares setNormalOperation");
        check(ms.contains("setResponseBean"), "declares setResponseBean");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_async"), "declares field _async");
        check(fs.contains("_asyncOpType"), "declares field _asyncOpType");
        check(fs.contains("_responseBean"), "declares field _responseBean");
        check(fs.contains("operation"), "declares field operation");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.Operation", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.processor.model.Operation,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
