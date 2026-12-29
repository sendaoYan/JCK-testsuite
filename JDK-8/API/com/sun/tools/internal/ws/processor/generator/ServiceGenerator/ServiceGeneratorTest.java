/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.generator.ServiceGenerator conformance: hierarchy and declared members via reflection.
 * @run main ServiceGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ServiceGeneratorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.generator.ServiceGenerator");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.generator.ServiceGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.generator.GeneratorBase"), "superclass com.sun.tools.internal.ws.processor.generator.GeneratorBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("writeAbsWSDLLocation"), "declares writeAbsWSDLLocation");
        check(ms.contains("writeClassLoaderBaseResourceWSDLLocation"), "declares writeClassLoaderBaseResourceWSDLLocation");
        check(ms.contains("writeClassLoaderResourceWSDLLocation"), "declares writeClassLoaderResourceWSDLLocation");
        check(ms.contains("writeDefaultGetPort"), "declares writeDefaultGetPort");
        check(ms.contains("writeGetPort"), "declares writeGetPort");
        check(ms.contains("writeGetWsdlLocation"), "declares writeGetWsdlLocation");
        check(ms.contains("writeResourceWSDLLocation"), "declares writeResourceWSDLLocation");
        check(ms.contains("writeWebEndpoint"), "declares writeWebEndpoint");
        check(ms.contains("writeWebServiceClientAnnotation"), "declares writeWebServiceClientAnnotation");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.Model", "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.processor.model.Model,com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
