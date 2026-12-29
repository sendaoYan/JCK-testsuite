/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Operation conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Operation");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Operation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addFault"), "declares addFault");
        check(ms.contains("getAllFaultBlocks"), "declares getAllFaultBlocks");
        check(ms.contains("getAllFaults"), "declares getAllFaults");
        check(ms.contains("getAllFaultsSet"), "declares getAllFaultsSet");
        check(ms.contains("getCustomizedName"), "declares getCustomizedName");
        check(ms.contains("getFaultCount"), "declares getFaultCount");
        check(ms.contains("getFaults"), "declares getFaults");
        check(ms.contains("getFaultsSet"), "declares getFaultsSet");
        check(ms.contains("getJavaMethod"), "declares getJavaMethod");
        check(ms.contains("getJavaMethodName"), "declares getJavaMethodName");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getRequest"), "declares getRequest");
        check(ms.contains("getResponse"), "declares getResponse");
        check(ms.contains("getSOAPAction"), "declares getSOAPAction");
        check(ms.contains("getStyle"), "declares getStyle");
        check(ms.contains("getUniqueName"), "declares getUniqueName");
        check(ms.contains("getUse"), "declares getUse");
        check(ms.contains("getWSDLPortTypeOperation"), "declares getWSDLPortTypeOperation");
        check(ms.contains("initializeFaultNames"), "declares initializeFaultNames");
        check(ms.contains("isOverloaded"), "declares isOverloaded");
        check(ms.contains("isWrapped"), "declares isWrapped");
        check(ms.contains("setCustomizedName"), "declares setCustomizedName");
        check(ms.contains("setFaultsSet"), "declares setFaultsSet");
        check(ms.contains("setJavaMethod"), "declares setJavaMethod");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setRequest"), "declares setRequest");
        check(ms.contains("setResponse"), "declares setResponse");
        check(ms.contains("setSOAPAction"), "declares setSOAPAction");
        check(ms.contains("setStyle"), "declares setStyle");
        check(ms.contains("setUniqueName"), "declares setUniqueName");
        check(ms.contains("setUse"), "declares setUse");
        check(ms.contains("setWSDLPortTypeOperation"), "declares setWSDLPortTypeOperation");
        check(ms.contains("setWrapped"), "declares setWrapped");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_faultNames"), "declares field _faultNames");
        check(fs.contains("_faults"), "declares field _faults");
        check(fs.contains("_isWrapped"), "declares field _isWrapped");
        check(fs.contains("_javaMethod"), "declares field _javaMethod");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_request"), "declares field _request");
        check(fs.contains("_response"), "declares field _response");
        check(fs.contains("_soapAction"), "declares field _soapAction");
        check(fs.contains("_style"), "declares field _style");
        check(fs.contains("_uniqueName"), "declares field _uniqueName");
        check(fs.contains("_use"), "declares field _use");
        check(fs.contains("customizedName"), "declares field customizedName");
        check(fs.contains("wsdlOperation"), "declares field wsdlOperation");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.Operation", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.processor.model.Operation,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
