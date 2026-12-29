/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaType conformance: hierarchy and declared members via reflection.
 * @run main JavaTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaTypeTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaType");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("doSetName"), "declares doSetName");
        check(ms.contains("getFormalName"), "declares getFormalName");
        check(ms.contains("getHolderName"), "declares getHolderName");
        check(ms.contains("getInitString"), "declares getInitString");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getRealName"), "declares getRealName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isHolder"), "declares isHolder");
        check(ms.contains("isHolderPresent"), "declares isHolderPresent");
        check(ms.contains("isPresent"), "declares isPresent");
        check(ms.contains("setFormalName"), "declares setFormalName");
        check(ms.contains("setHolder"), "declares setHolder");
        check(ms.contains("setHolderName"), "declares setHolderName");
        check(ms.contains("setHolderPresent"), "declares setHolderPresent");
        check(ms.contains("setInitString"), "declares setInitString");
        check(ms.contains("setPresent"), "declares setPresent");
        check(ms.contains("setRealName"), "declares setRealName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("holder"), "declares field holder");
        check(fs.contains("holderName"), "declares field holderName");
        check(fs.contains("holderPresent"), "declares field holderPresent");
        check(fs.contains("initString"), "declares field initString");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("present"), "declares field present");
        check(fs.contains("realName"), "declares field realName");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeAndAnnotation"), "declares ctor(com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeAndAnnotation)");
        check(hasCtor(c, "java.lang.String", "boolean", "java.lang.String"), "declares ctor(java.lang.String,boolean,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "boolean", "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,boolean,java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
