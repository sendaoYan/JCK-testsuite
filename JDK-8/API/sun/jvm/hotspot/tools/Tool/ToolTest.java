/*
 * @test
 * @summary sun.jvm.hotspot.tools.Tool conformance: hierarchy and declared members via reflection.
 * @run main ToolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ToolTest {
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
        Class<?> c = load("sun.jvm.hotspot.tools.Tool");
        check(c.getName().equals("sun.jvm.hotspot.tools.Tool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Runnable"), "implements java.lang.Runnable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("execute"), "declares execute");
        check(ms.contains("getAgent"), "declares getAgent");
        check(ms.contains("getDebugeeType"), "declares getDebugeeType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("needsJavaPrefix"), "declares needsJavaPrefix");
        check(ms.contains("printFlagsUsage"), "declares printFlagsUsage");
        check(ms.contains("printUsage"), "declares printUsage");
        check(ms.contains("setAgent"), "declares setAgent");
        check(ms.contains("setDebugeeType"), "declares setDebugeeType");
        check(ms.contains("start"), "declares start");
        check(ms.contains("startInternal"), "declares startInternal");
        check(ms.contains("stop"), "declares stop");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUGEE_CORE"), "declares field DEBUGEE_CORE");
        check(fs.contains("DEBUGEE_PID"), "declares field DEBUGEE_PID");
        check(fs.contains("DEBUGEE_REMOTE"), "declares field DEBUGEE_REMOTE");
        check(fs.contains("agent"), "declares field agent");
        check(fs.contains("debugeeType"), "declares field debugeeType");
        check(fs.contains("jvmDebugger"), "declares field jvmDebugger");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
