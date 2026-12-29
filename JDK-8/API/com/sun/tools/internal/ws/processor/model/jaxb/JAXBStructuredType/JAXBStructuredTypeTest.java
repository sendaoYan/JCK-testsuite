/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.jaxb.JAXBStructuredType conformance: hierarchy and declared members via reflection.
 * @run main JAXBStructuredTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXBStructuredTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.jaxb.JAXBStructuredType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.jaxb.JAXBStructuredType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.jaxb.JAXBType"), "superclass com.sun.tools.internal.ws.processor.model.jaxb.JAXBType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("addSubtype"), "declares addSubtype");
        check(ms.contains("getElementMembers"), "declares getElementMembers");
        check(ms.contains("getElementMembersCount"), "declares getElementMembersCount");
        check(ms.contains("getElementMembersList"), "declares getElementMembersList");
        check(ms.contains("getParentType"), "declares getParentType");
        check(ms.contains("getSubtypes"), "declares getSubtypes");
        check(ms.contains("getSubtypesSet"), "declares getSubtypesSet");
        check(ms.contains("isUnwrapped"), "declares isUnwrapped");
        check(ms.contains("setElementMembersList"), "declares setElementMembersList");
        check(ms.contains("setParentType"), "declares setParentType");
        check(ms.contains("setSubtypesSet"), "declares setSubtypesSet");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_elementMembers"), "declares field _elementMembers");
        check(fs.contains("_elementMembersByName"), "declares field _elementMembersByName");
        check(fs.contains("_parentType"), "declares field _parentType");
        check(fs.contains("_subtypes"), "declares field _subtypes");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.jaxb.JAXBType"), "declares ctor(com.sun.tools.internal.ws.processor.model.jaxb.JAXBType)");
        check(hasCtor(c, "javax.xml.namespace.QName"), "declares ctor(javax.xml.namespace.QName)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.java.JavaStructureType"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.java.JavaStructureType)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
