/*
 * @test
 * @summary com.sun.xml.internal.xsom.parser.SchemaDocument conformance: hierarchy and declared members via reflection.
 * @run main SchemaDocumentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaDocumentTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.parser.SchemaDocument");
        check(c.getName().equals("com.sun.xml.internal.xsom.parser.SchemaDocument"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getImportedDocuments"), "declares getImportedDocuments");
        check(ms.contains("getIncludedDocuments"), "declares getIncludedDocuments");
        check(ms.contains("getReferencedDocuments"), "declares getReferencedDocuments");
        check(ms.contains("getReferers"), "declares getReferers");
        check(ms.contains("getSchema"), "declares getSchema");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("getTargetNamespace"), "declares getTargetNamespace");
        check(ms.contains("imports"), "declares imports");
        check(ms.contains("includes"), "declares includes");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
