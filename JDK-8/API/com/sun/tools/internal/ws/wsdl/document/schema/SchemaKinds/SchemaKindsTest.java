/*
 * @test
 * @summary com.sun.tools.internal.ws.wsdl.document.schema.SchemaKinds conformance: hierarchy and declared members via reflection.
 * @run main SchemaKindsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaKindsTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wsdl.document.schema.SchemaKinds");
        check(c.getName().equals("com.sun.tools.internal.ws.wsdl.document.schema.SchemaKinds"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("XSD_ATTRIBUTE"), "declares field XSD_ATTRIBUTE");
        check(fs.contains("XSD_ATTRIBUTE_GROUP"), "declares field XSD_ATTRIBUTE_GROUP");
        check(fs.contains("XSD_CONSTRAINT"), "declares field XSD_CONSTRAINT");
        check(fs.contains("XSD_ELEMENT"), "declares field XSD_ELEMENT");
        check(fs.contains("XSD_GROUP"), "declares field XSD_GROUP");
        check(fs.contains("XSD_IDENTITY_CONSTRAINT"), "declares field XSD_IDENTITY_CONSTRAINT");
        check(fs.contains("XSD_NOTATION"), "declares field XSD_NOTATION");
        check(fs.contains("XSD_TYPE"), "declares field XSD_TYPE");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
