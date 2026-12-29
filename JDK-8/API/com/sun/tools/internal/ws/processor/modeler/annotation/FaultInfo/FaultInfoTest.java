/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.modeler.annotation.FaultInfo conformance: hierarchy and declared members via reflection.
 * @run main FaultInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FaultInfoTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.modeler.annotation.FaultInfo");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.modeler.annotation.FaultInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBeanName"), "declares getBeanName");
        check(ms.contains("getBeanTypeMoniker"), "declares getBeanTypeMoniker");
        check(ms.contains("getElementName"), "declares getElementName");
        check(ms.contains("isWsdlException"), "declares isWsdlException");
        check(ms.contains("setBeanName"), "declares setBeanName");
        check(ms.contains("setBeanTypeMoniker"), "declares setBeanTypeMoniker");
        check(ms.contains("setElementName"), "declares setElementName");
        check(ms.contains("setIsWsdlException"), "declares setIsWsdlException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("beanName"), "declares field beanName");
        check(fs.contains("beanTypeMoniker"), "declares field beanTypeMoniker");
        check(fs.contains("elementName"), "declares field elementName");
        check(fs.contains("isWsdlException"), "declares field isWsdlException");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.internal.ws.processor.modeler.annotation.TypeMoniker", "boolean"), "declares ctor(com.sun.tools.internal.ws.processor.modeler.annotation.TypeMoniker,boolean)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "boolean"), "declares ctor(java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
