/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.MemberSubmissionAddressingExtensionHandler conformance: hierarchy and declared members via reflection.
 * @run main MemberSubmissionAddressingExtensionHandlerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemberSubmissionAddressingExtensionHandlerTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.MemberSubmissionAddressingExtensionHandler");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.MemberSubmissionAddressingExtensionHandler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.parser.W3CAddressingExtensionHandler"), "superclass com.sun.tools.internal.ws.wsdl.parser.W3CAddressingExtensionHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fail"), "declares fail");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("getWSDLExtensionQName"), "declares getWSDLExtensionQName");
        check(ms.contains("handleFaultExtension"), "declares handleFaultExtension");
        check(ms.contains("handleInputExtension"), "declares handleInputExtension");
        check(ms.contains("handleOutputExtension"), "declares handleOutputExtension");
        check(ms.contains("handlePortExtension"), "declares handlePortExtension");
        check(ms.contains("warn"), "declares warn");
        check(ms.contains("warnEmptyAction"), "declares warnEmptyAction");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errReceiver"), "declares field errReceiver");
        check(fs.contains("extensionModeOn"), "declares field extensionModeOn");
        check(hasCtor(c, "java.util.Map", "com.sun.tools.internal.ws.wscompile.ErrorReceiver", "boolean"), "declares ctor(java.util.Map,com.sun.tools.internal.ws.wscompile.ErrorReceiver,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
