/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.framework.AbstractDocument conformance: hierarchy and declared members via reflection.
 * @run main AbstractDocumentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractDocumentTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.framework.AbstractDocument");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.framework.AbstractDocument"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addImportedDocument"), "declares addImportedDocument");
        check(ms.contains("addImportedEntity"), "declares addImportedEntity");
        check(ms.contains("addIncludedDocument"), "declares addIncludedDocument");
        check(ms.contains("addIncludedEntity"), "declares addIncludedEntity");
        check(ms.contains("define"), "declares define");
        check(ms.contains("find"), "declares find");
        check(ms.contains("getMap"), "declares getMap");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("isImportedDocument"), "declares isImportedDocument");
        check(ms.contains("isIncludedDocument"), "declares isIncludedDocument");
        check(ms.contains("setSystemId"), "declares setSystemId");
        check(ms.contains("validate"), "declares validate");
        check(ms.contains("validateLocally"), "declares validateLocally");
        check(ms.contains("withAllSubEntitiesDo"), "declares withAllSubEntitiesDo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_systemId"), "declares field _systemId");
        check(fs.contains("errReceiver"), "declares field errReceiver");
        check(fs.contains("forest"), "declares field forest");
        check(fs.contains("importedDocuments"), "declares field importedDocuments");
        check(fs.contains("importedEntities"), "declares field importedEntities");
        check(fs.contains("includedDocuments"), "declares field includedDocuments");
        check(fs.contains("includedEntities"), "declares field includedEntities");
        check(fs.contains("kinds"), "declares field kinds");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.parser.MetadataFinder", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.parser.MetadataFinder,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
