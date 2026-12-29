/*
 * @test
 * @summary com.sun.tools.internal.ws.wscompile.WsimportTool conformance: hierarchy and declared members via reflection.
 * @run main WsimportToolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class WsimportToolTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.wscompile.WsimportTool");
        check(c.getName().equals("com.sun.tools.internal.ws.wscompile.WsimportTool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClassesToGeneratedFiles"), "declares addClassesToGeneratedFiles");
        check(ms.contains("buildWsdlModel"), "declares buildWsdlModel");
        check(ms.contains("compileGeneratedClasses"), "declares compileGeneratedClasses");
        check(ms.contains("createClasspathString"), "declares createClasspathString");
        check(ms.contains("deleteGeneratedFiles"), "declares deleteGeneratedFiles");
        check(ms.contains("generateCode"), "declares generateCode");
        check(ms.contains("jarArtifacts"), "declares jarArtifacts");
        check(ms.contains("parseArguments"), "declares parseArguments");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setEntityResolver"), "declares setEntityResolver");
        check(ms.contains("usage"), "declares usage");
        check(ms.contains("useBootClasspath"), "declares useBootClasspath");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("WSIMPORT"), "declares field WSIMPORT");
        check(fs.contains("container"), "declares field container");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("out"), "declares field out");
        check(hasCtor(c, "java.io.OutputStream"), "declares ctor(java.io.OutputStream)");
        check(hasCtor(c, "java.io.OutputStream", "com.sun.xml.internal.ws.api.server.Container"), "declares ctor(java.io.OutputStream,com.sun.xml.internal.ws.api.server.Container)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
