/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.parser.MetadataFinder conformance: hierarchy and declared members via reflection.
 * @run main MetadataFinderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MetadataFinderTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.parser.MetadataFinder");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.parser.MetadataFinder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.wsdl.parser.DOMForest"), "superclass com.sun.tools.internal.ws.wsdl.parser.DOMForest");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getFromMetadataResolver"), "declares getFromMetadataResolver");
        check(ms.contains("getRootWSDL"), "declares getRootWSDL");
        check(ms.contains("getRootWSDLs"), "declares getRootWSDLs");
        check(ms.contains("identifyRootWsdls"), "declares identifyRootWsdls");
        check(ms.contains("parseMetadata"), "declares parseMetadata");
        check(ms.contains("parseWSDL"), "declares parseWSDL");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("isMexMetadata"), "declares field isMexMetadata");
        check(fs.contains("rootWSDL"), "declares field rootWSDL");
        check(fs.contains("rootWsdls"), "declares field rootWsdls");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.parser.InternalizationLogic", "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.parser.InternalizationLogic,com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
