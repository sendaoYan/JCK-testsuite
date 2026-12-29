/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.JAXWSBindingExtensionHandler conformance: hierarchy and declared members via reflection.
 * @run main JAXWSBindingExtensionHandlerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXWSBindingExtensionHandlerTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.JAXWSBindingExtensionHandler");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.JAXWSBindingExtensionHandler"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.parser.AbstractExtensionHandler"), "superclass com.sun.tools.internal.ws.wsdl.parser.AbstractExtensionHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("evaluateXPathNode"), "declares evaluateXPathNode");
        check(ms.contains("getJAXWSExtension"), "declares getJAXWSExtension");
        check(ms.contains("getJavaDoc"), "declares getJavaDoc");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("handleBindingExtension"), "declares handleBindingExtension");
        check(ms.contains("handleBindingOperation"), "declares handleBindingOperation");
        check(ms.contains("handleDefinitionsExtension"), "declares handleDefinitionsExtension");
        check(ms.contains("handleFaultExtension"), "declares handleFaultExtension");
        check(ms.contains("handleOperationExtension"), "declares handleOperationExtension");
        check(ms.contains("handlePortExtension"), "declares handlePortExtension");
        check(ms.contains("handlePortTypeExtension"), "declares handlePortTypeExtension");
        check(ms.contains("handlePortTypeOperation"), "declares handlePortTypeOperation");
        check(ms.contains("handleServiceExtension"), "declares handleServiceExtension");
        check(ms.contains("parseAsynMapping"), "declares parseAsynMapping");
        check(ms.contains("parseClass"), "declares parseClass");
        check(ms.contains("parseGlobalJAXWSBindings"), "declares parseGlobalJAXWSBindings");
        check(ms.contains("parseMethod"), "declares parseMethod");
        check(ms.contains("parseMimeContent"), "declares parseMimeContent");
        check(ms.contains("parsePackage"), "declares parsePackage");
        check(ms.contains("parseParameter"), "declares parseParameter");
        check(ms.contains("parseProvider"), "declares parseProvider");
        check(ms.contains("parseWrapperStyle"), "declares parseWrapperStyle");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("xpath"), "declares field xpath");
        check(fs.contains("xpf"), "declares field xpf");
        check(hasCtor(c, "java.util.Map"), "declares ctor(java.util.Map)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
