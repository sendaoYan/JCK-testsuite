/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.soap.SOAPHeader conformance: hierarchy and declared members via reflection.
 * @run main SOAPHeaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SOAPHeaderTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.soap.SOAPHeader");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.soap.SOAPHeader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl"), "superclass com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("add"), "declares add");
        check(ms.contains("faults"), "declares faults");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("getEncodingStyle"), "declares getEncodingStyle");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getNamespace"), "declares getNamespace");
        check(ms.contains("getPart"), "declares getPart");
        check(ms.contains("getUse"), "declares getUse");
        check(ms.contains("isEncoded"), "declares isEncoded");
        check(ms.contains("isLiteral"), "declares isLiteral");
        check(ms.contains("setEncodingStyle"), "declares setEncodingStyle");
        check(ms.contains("setMessage"), "declares setMessage");
        check(ms.contains("setNamespace"), "declares setNamespace");
        check(ms.contains("setPart"), "declares setPart");
        check(ms.contains("setUse"), "declares setUse");
        check(ms.contains("validateThis"), "declares validateThis");
        check(ms.contains("withAllQNamesDo"), "declares withAllQNamesDo");
        check(ms.contains("withAllSubEntitiesDo"), "declares withAllSubEntitiesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_encodingStyle"), "declares field _encodingStyle");
        check(fs.contains("_faults"), "declares field _faults");
        check(fs.contains("_message"), "declares field _message");
        check(fs.contains("_namespace"), "declares field _namespace");
        check(fs.contains("_part"), "declares field _part");
        check(fs.contains("_use"), "declares field _use");
        check(hasCtor(c, "org.xml.sax.Locator"), "declares ctor(org.xml.sax.Locator)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
