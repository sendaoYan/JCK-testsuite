/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaInterface conformance: hierarchy and declared members via reflection.
 * @run main JavaInterfaceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaInterfaceTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaInterface");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaInterface"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addInterface"), "declares addInterface");
        check(ms.contains("addMethod"), "declares addMethod");
        check(ms.contains("getFormalName"), "declares getFormalName");
        check(ms.contains("getImpl"), "declares getImpl");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getInterfacesList"), "declares getInterfacesList");
        check(ms.contains("getJavaDoc"), "declares getJavaDoc");
        check(ms.contains("getMethods"), "declares getMethods");
        check(ms.contains("getMethodsList"), "declares getMethodsList");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getRealName"), "declares getRealName");
        check(ms.contains("getSimpleName"), "declares getSimpleName");
        check(ms.contains("hasInterface"), "declares hasInterface");
        check(ms.contains("hasMethod"), "declares hasMethod");
        check(ms.contains("setFormalName"), "declares setFormalName");
        check(ms.contains("setImpl"), "declares setImpl");
        check(ms.contains("setInterfacesList"), "declares setInterfacesList");
        check(ms.contains("setJavaDoc"), "declares setJavaDoc");
        check(ms.contains("setMethodsList"), "declares setMethodsList");
        check(ms.contains("setRealName"), "declares setRealName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("impl"), "declares field impl");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("methods"), "declares field methods");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("realName"), "declares field realName");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
