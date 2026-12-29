/*
 * @test
 * @summary com.sun.xml.internal.xsom.XSSchemaSet conformance: hierarchy and declared members via reflection.
 * @run main XSSchemaSetTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class XSSchemaSetTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.XSSchemaSet");
        check(c.getName().equals("com.sun.xml.internal.xsom.XSSchemaSet"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAnySimpleType"), "declares getAnySimpleType");
        check(ms.contains("getAnyType"), "declares getAnyType");
        check(ms.contains("getAttGroupDecl"), "declares getAttGroupDecl");
        check(ms.contains("getAttributeDecl"), "declares getAttributeDecl");
        check(ms.contains("getComplexType"), "declares getComplexType");
        check(ms.contains("getElementDecl"), "declares getElementDecl");
        check(ms.contains("getEmpty"), "declares getEmpty");
        check(ms.contains("getIdentityConstraint"), "declares getIdentityConstraint");
        check(ms.contains("getModelGroupDecl"), "declares getModelGroupDecl");
        check(ms.contains("getSchema"), "declares getSchema");
        check(ms.contains("getSchemaSize"), "declares getSchemaSize");
        check(ms.contains("getSchemas"), "declares getSchemas");
        check(ms.contains("getSimpleType"), "declares getSimpleType");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("iterateAttGroupDecls"), "declares iterateAttGroupDecls");
        check(ms.contains("iterateAttributeDecls"), "declares iterateAttributeDecls");
        check(ms.contains("iterateComplexTypes"), "declares iterateComplexTypes");
        check(ms.contains("iterateElementDecls"), "declares iterateElementDecls");
        check(ms.contains("iterateIdentityConstraints"), "declares iterateIdentityConstraints");
        check(ms.contains("iterateModelGroupDecls"), "declares iterateModelGroupDecls");
        check(ms.contains("iterateNotations"), "declares iterateNotations");
        check(ms.contains("iterateSchema"), "declares iterateSchema");
        check(ms.contains("iterateSimpleTypes"), "declares iterateSimpleTypes");
        check(ms.contains("iterateTypes"), "declares iterateTypes");
        check(ms.contains("select"), "declares select");
        check(ms.contains("selectSingle"), "declares selectSingle");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
