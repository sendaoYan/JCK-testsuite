/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBinding conformance: hierarchy and declared members via reflection.
 * @run main JAXWSBindingTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXWSBindingTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBinding");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBinding"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl"), "superclass com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExtension"), "declares addExtension");
        check(ms.contains("addJaxbBindings"), "declares addJaxbBindings");
        check(ms.contains("addParameter"), "declares addParameter");
        check(ms.contains("extensions"), "declares extensions");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getJaxbBindings"), "declares getJaxbBindings");
        check(ms.contains("getJaxwsPackage"), "declares getJaxwsPackage");
        check(ms.contains("getMethodName"), "declares getMethodName");
        check(ms.contains("getNode"), "declares getNode");
        check(ms.contains("getParameterName"), "declares getParameterName");
        check(ms.contains("getVersion"), "declares getVersion");
        check(ms.contains("getWSDLElementName"), "declares getWSDLElementName");
        check(ms.contains("getWsdlLocation"), "declares getWsdlLocation");
        check(ms.contains("getWsdlNamespace"), "declares getWsdlNamespace");
        check(ms.contains("isEnableAsyncMapping"), "declares isEnableAsyncMapping");
        check(ms.contains("isEnableMimeContentMapping"), "declares isEnableMimeContentMapping");
        check(ms.contains("isEnableWrapperStyle"), "declares isEnableWrapperStyle");
        check(ms.contains("isProvider"), "declares isProvider");
        check(ms.contains("parameters"), "declares parameters");
        check(ms.contains("setClassName"), "declares setClassName");
        check(ms.contains("setEnableAsyncMapping"), "declares setEnableAsyncMapping");
        check(ms.contains("setEnableMimeContentMapping"), "declares setEnableMimeContentMapping");
        check(ms.contains("setEnableWrapperStyle"), "declares setEnableWrapperStyle");
        check(ms.contains("setJaxwsPackage"), "declares setJaxwsPackage");
        check(ms.contains("setMethodName"), "declares setMethodName");
        check(ms.contains("setNode"), "declares setNode");
        check(ms.contains("setProvider"), "declares setProvider");
        check(ms.contains("setVersion"), "declares setVersion");
        check(ms.contains("setWsdlLocation"), "declares setWsdlLocation");
        check(ms.contains("setWsdlNamespace"), "declares setWsdlNamespace");
        check(ms.contains("validateThis"), "declares validateThis");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("className"), "declares field className");
        check(fs.contains("enableAsyncMapping"), "declares field enableAsyncMapping");
        check(fs.contains("enableMimeContentMapping"), "declares field enableMimeContentMapping");
        check(fs.contains("enableWrapperStyle"), "declares field enableWrapperStyle");
        check(fs.contains("isProvider"), "declares field isProvider");
        check(fs.contains("jaxbBindings"), "declares field jaxbBindings");
        check(fs.contains("jaxwsPackage"), "declares field jaxwsPackage");
        check(fs.contains("methodName"), "declares field methodName");
        check(fs.contains("node"), "declares field node");
        check(fs.contains("parameters"), "declares field parameters");
        check(fs.contains("version"), "declares field version");
        check(fs.contains("wsdlLocation"), "declares field wsdlLocation");
        check(fs.contains("wsdlNamespace"), "declares field wsdlNamespace");
        check(hasCtor(c, "org.xml.sax.Locator"), "declares ctor(org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
