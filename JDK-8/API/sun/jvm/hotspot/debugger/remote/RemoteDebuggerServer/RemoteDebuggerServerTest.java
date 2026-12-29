/*
 * @test
 * @summary sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer conformance: hierarchy and declared members via reflection.
 * @run main RemoteDebuggerServerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RemoteDebuggerServerTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer");
        check(c.getName().equals("sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.rmi.server.UnicastRemoteObject"), "superclass java.rmi.server.UnicastRemoteObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.remote.RemoteDebugger"), "implements sun.jvm.hotspot.debugger.remote.RemoteDebugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("areThreadsEqual"), "declares areThreadsEqual");
        check(ms.contains("consoleExecuteCommand"), "declares consoleExecuteCommand");
        check(ms.contains("getCPU"), "declares getCPU");
        check(ms.contains("getConsolePrompt"), "declares getConsolePrompt");
        check(ms.contains("getHeapOopSize"), "declares getHeapOopSize");
        check(ms.contains("getJBooleanSize"), "declares getJBooleanSize");
        check(ms.contains("getJByteSize"), "declares getJByteSize");
        check(ms.contains("getJCharSize"), "declares getJCharSize");
        check(ms.contains("getJDoubleSize"), "declares getJDoubleSize");
        check(ms.contains("getJFloatSize"), "declares getJFloatSize");
        check(ms.contains("getJIntSize"), "declares getJIntSize");
        check(ms.contains("getJLongSize"), "declares getJLongSize");
        check(ms.contains("getJShortSize"), "declares getJShortSize");
        check(ms.contains("getKlassPtrSize"), "declares getKlassPtrSize");
        check(ms.contains("getMachineDescription"), "declares getMachineDescription");
        check(ms.contains("getNarrowKlassBase"), "declares getNarrowKlassBase");
        check(ms.contains("getNarrowKlassShift"), "declares getNarrowKlassShift");
        check(ms.contains("getNarrowOopBase"), "declares getNarrowOopBase");
        check(ms.contains("getNarrowOopShift"), "declares getNarrowOopShift");
        check(ms.contains("getOS"), "declares getOS");
        check(ms.contains("getThreadHashCode"), "declares getThreadHashCode");
        check(ms.contains("getThreadIntegerRegisterSet"), "declares getThreadIntegerRegisterSet");
        check(ms.contains("getThreadProxy"), "declares getThreadProxy");
        check(ms.contains("hasConsole"), "declares hasConsole");
        check(ms.contains("lookupInProcess"), "declares lookupInProcess");
        check(ms.contains("readBytesFromProcess"), "declares readBytesFromProcess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debugger"), "declares field debugger");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Debugger"), "declares ctor(sun.jvm.hotspot.debugger.Debugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
