/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.ModelObject conformance: hierarchy and declared members via reflection.
 * @run main ModelObjectTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelObjectTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.ModelObject");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getEntity"), "declares getEntity");
        check(ms.contains("getJavaDoc"), "declares getJavaDoc");
        check(ms.contains("getLocator"), "declares getLocator");
        check(ms.contains("getProperties"), "declares getProperties");
        check(ms.contains("getPropertiesMap"), "declares getPropertiesMap");
        check(ms.contains("getProperty"), "declares getProperty");
        check(ms.contains("removeProperty"), "declares removeProperty");
        check(ms.contains("setErrorReceiver"), "declares setErrorReceiver");
        check(ms.contains("setJavaDoc"), "declares setJavaDoc");
        check(ms.contains("setPropertiesMap"), "declares setPropertiesMap");
        check(ms.contains("setProperty"), "declares setProperty");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_properties"), "declares field _properties");
        check(fs.contains("entity"), "declares field entity");
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("javaDoc"), "declares field javaDoc");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.framework.Entity"), "declares ctor(com.sun.tools.internal.ws.wsdl.framework.Entity)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
