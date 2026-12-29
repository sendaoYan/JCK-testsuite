/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaMethod conformance: hierarchy and declared members via reflection.
 * @run main JavaMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaMethodTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaMethod");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addException"), "declares addException");
        check(ms.contains("addParameter"), "declares addParameter");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getParameter"), "declares getParameter");
        check(ms.contains("getParametersList"), "declares getParametersList");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getUniqueName"), "declares getUniqueName");
        check(ms.contains("hasParameter"), "declares hasParameter");
        check(ms.contains("setReturnType"), "declares setReturnType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("errorReceiver"), "declares field errorReceiver");
        check(fs.contains("exceptions"), "declares field exceptions");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("parameters"), "declares field parameters");
        check(fs.contains("returnType"), "declares field returnType");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.ws.wscompile.WsimportOptions", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(java.lang.String,com.sun.tools.internal.ws.wscompile.WsimportOptions,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
