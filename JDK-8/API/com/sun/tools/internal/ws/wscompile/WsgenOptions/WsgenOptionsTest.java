/*
 * @test
 * @summary com.sun.tools.internal.ws.wscompile.WsgenOptions conformance: hierarchy and declared members via reflection.
 * @run main WsgenOptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WsgenOptionsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wscompile.WsgenOptions");
        check(c.getName().equals("com.sun.tools.internal.ws.wscompile.WsgenOptions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wscompile.Options"), "superclass com.sun.tools.internal.ws.wscompile.Options");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFile"), "declares addFile");
        check(ms.contains("getBindingID"), "declares getBindingID");
        check(ms.contains("getClass"), "declares getClass");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("validate"), "declares validate");
        check(ms.contains("validateArguments"), "declares validateArguments");
        check(ms.contains("validateBinding"), "declares validateBinding");
        check(ms.contains("validateEndpointClass"), "declares validateEndpointClass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HTTP"), "declares field HTTP");
        check(fs.contains("PORTNAME_OPTION"), "declares field PORTNAME_OPTION");
        check(fs.contains("SERVICENAME_OPTION"), "declares field SERVICENAME_OPTION");
        check(fs.contains("SOAP11"), "declares field SOAP11");
        check(fs.contains("X_SOAP12"), "declares field X_SOAP12");
        check(fs.contains("doNotOverWrite"), "declares field doNotOverWrite");
        check(fs.contains("endpoint"), "declares field endpoint");
        check(fs.contains("endpoints"), "declares field endpoints");
        check(fs.contains("externalMetadataFiles"), "declares field externalMetadataFiles");
        check(fs.contains("genWsdl"), "declares field genWsdl");
        check(fs.contains("inlineSchemas"), "declares field inlineSchemas");
        check(fs.contains("isImplClass"), "declares field isImplClass");
        check(fs.contains("nonclassDestDir"), "declares field nonclassDestDir");
        check(fs.contains("nonstdProtocols"), "declares field nonstdProtocols");
        check(fs.contains("portName"), "declares field portName");
        check(fs.contains("protocol"), "declares field protocol");
        check(fs.contains("protocolSet"), "declares field protocolSet");
        check(fs.contains("protocols"), "declares field protocols");
        check(fs.contains("serviceName"), "declares field serviceName");
        check(fs.contains("wsgenReport"), "declares field wsgenReport");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
