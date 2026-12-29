/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.jaxb.JAXBElementMember conformance: hierarchy and declared members via reflection.
 * @run main JAXBElementMemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JAXBElementMemberTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.jaxb.JAXBElementMember");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.jaxb.JAXBElementMember"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getJavaStructureMember"), "declares getJavaStructureMember");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("isRepeated"), "declares isRepeated");
        check(ms.contains("setInherited"), "declares setInherited");
        check(ms.contains("setJavaStructureMember"), "declares setJavaStructureMember");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setProperty"), "declares setProperty");
        check(ms.contains("setRepeated"), "declares setRepeated");
        check(ms.contains("setType"), "declares setType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JAXB_UNIQUE_PARRAM"), "declares field JAXB_UNIQUE_PARRAM");
        check(fs.contains("_javaStructureMember"), "declares field _javaStructureMember");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_prop"), "declares field _prop");
        check(fs.contains("_repeated"), "declares field _repeated");
        check(fs.contains("_type"), "declares field _type");
        check(fs.contains("isInherited"), "declares field isInherited");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.jaxb.JAXBType"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.jaxb.JAXBType)");
        check(hasCtor(c, "javax.xml.namespace.QName", "com.sun.tools.internal.ws.processor.model.jaxb.JAXBType", "com.sun.tools.internal.ws.processor.model.java.JavaStructureMember"), "declares ctor(javax.xml.namespace.QName,com.sun.tools.internal.ws.processor.model.jaxb.JAXBType,com.sun.tools.internal.ws.processor.model.java.JavaStructureMember)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
