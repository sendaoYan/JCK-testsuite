/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Model conformance: hierarchy and declared members via reflection.
 * @run main ModelTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Model");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Model"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("addExtraType"), "declares addExtraType");
        check(ms.contains("addService"), "declares addService");
        check(ms.contains("getExtraTypes"), "declares getExtraTypes");
        check(ms.contains("getExtraTypesSet"), "declares getExtraTypesSet");
        check(ms.contains("getJAXBModel"), "declares getJAXBModel");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getServiceByName"), "declares getServiceByName");
        check(ms.contains("getServices"), "declares getServices");
        check(ms.contains("getSource"), "declares getSource");
        check(ms.contains("getTargetNamespaceURI"), "declares getTargetNamespaceURI");
        check(ms.contains("initializeServicesByName"), "declares initializeServicesByName");
        check(ms.contains("setExtraTypesSet"), "declares setExtraTypesSet");
        check(ms.contains("setJAXBModel"), "declares setJAXBModel");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setServices"), "declares setServices");
        check(ms.contains("setSource"), "declares setSource");
        check(ms.contains("setTargetNamespaceURI"), "declares setTargetNamespaceURI");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("extraTypes"), "declares field extraTypes");
        check(fs.contains("jaxBModel"), "declares field jaxBModel");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("services"), "declares field services");
        check(fs.contains("servicesByName"), "declares field servicesByName");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("targetNamespace"), "declares field targetNamespace");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
