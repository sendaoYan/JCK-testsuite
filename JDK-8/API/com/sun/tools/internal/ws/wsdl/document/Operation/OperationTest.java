/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.Operation conformance: hierarchy and declared members via reflection.
 * @run main OperationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OperationTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.Operation");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.Operation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.Entity"), "superclass com.sun.tools.internal.ws.wsdl.framework.Entity");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.ws.api.wsdl.TWSDLOperation"), "implements com.sun.tools.internal.ws.api.wsdl.TWSDLOperation");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addExtension"), "declares addExtension");
        check(ms.contains("addFault"), "declares addFault");
        check(ms.contains("extensions"), "declares extensions");
        check(ms.contains("faults"), "declares faults");
        check(ms.contains("getDocumentation"), "declares getDocumentation");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getFaults"), "declares getFaults");
        check(ms.contains("getInput"), "declares getInput");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameValue"), "declares getNameValue");
        check(ms.contains("getNamespaceURI"), "declares getNamespaceURI");
        check(ms.contains("getOutput"), "declares getOutput");
        check(ms.contains("getParameterOrder"), "declares getParameterOrder");
        check(ms.contains("getParent"), "declares getParent");
        check(ms.contains("getStyle"), "declares getStyle");
        check(ms.contains("getUniqueKey"), "declares getUniqueKey");
        check(ms.contains("getWSDLElementName"), "declares getWSDLElementName");
        check(ms.contains("putFault"), "declares putFault");
        check(ms.contains("setDocumentation"), "declares setDocumentation");
        check(ms.contains("setInput"), "declares setInput");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setOutput"), "declares setOutput");
        check(ms.contains("setParameterOrder"), "declares setParameterOrder");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("setStyle"), "declares setStyle");
        check(ms.contains("validateThis"), "declares validateThis");
        check(ms.contains("withAllSubEntitiesDo"), "declares withAllSubEntitiesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_documentation"), "declares field _documentation");
        check(fs.contains("_faults"), "declares field _faults");
        check(fs.contains("_helper"), "declares field _helper");
        check(fs.contains("_input"), "declares field _input");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_output"), "declares field _output");
        check(fs.contains("_parameterOrder"), "declares field _parameterOrder");
        check(fs.contains("_style"), "declares field _style");
        check(fs.contains("_uniqueKey"), "declares field _uniqueKey");
        check(fs.contains("faultClassMap"), "declares field faultClassMap");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("unmodifiableFaultClassMap"), "declares field unmodifiableFaultClassMap");
        check(hasCtor(c, "org.xml.sax.Locator"), "declares ctor(org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
