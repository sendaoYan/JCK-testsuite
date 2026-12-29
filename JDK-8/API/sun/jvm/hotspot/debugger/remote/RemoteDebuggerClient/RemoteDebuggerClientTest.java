/*
 * @test
 * @summary sun.jvm.hotspot.debugger.remote.RemoteDebuggerClient conformance: hierarchy and declared members via reflection.
 * @run main RemoteDebuggerClientTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RemoteDebuggerClientTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.remote.RemoteDebuggerClient");
        check(c.getName().equals("sun.jvm.hotspot.debugger.remote.RemoteDebuggerClient"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.DebuggerBase"), "superclass sun.jvm.hotspot.debugger.DebuggerBase");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.JVMDebugger"), "implements sun.jvm.hotspot.debugger.JVMDebugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressValueToString"), "declares addressValueToString");
        check(ms.contains("areThreadsEqual"), "declares areThreadsEqual");
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("configureJavaPrimitiveTypeSizes"), "declares configureJavaPrimitiveTypeSizes");
        check(ms.contains("consoleExecuteCommand"), "declares consoleExecuteCommand");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getCDebugger"), "declares getCDebugger");
        check(ms.contains("getCPU"), "declares getCPU");
        check(ms.contains("getConsolePrompt"), "declares getConsolePrompt");
        check(ms.contains("getMachineDescription"), "declares getMachineDescription");
        check(ms.contains("getOS"), "declares getOS");
        check(ms.contains("getProcessList"), "declares getProcessList");
        check(ms.contains("getRemoteProcessAddressSize"), "declares getRemoteProcessAddressSize");
        check(ms.contains("getThreadForIdentifierAddress"), "declares getThreadForIdentifierAddress");
        check(ms.contains("getThreadForThreadId"), "declares getThreadForThreadId");
        check(ms.contains("getThreadHashCode"), "declares getThreadHashCode");
        check(ms.contains("getThreadIntegerRegisterSet"), "declares getThreadIntegerRegisterSet");
        check(ms.contains("hasConsole"), "declares hasConsole");
        check(ms.contains("hasProcessList"), "declares hasProcessList");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupOop"), "declares lookupOop");
        check(ms.contains("newAddress"), "declares newAddress");
        check(ms.contains("parseAddress"), "declares parseAddress");
        check(ms.contains("readAddress"), "declares readAddress");
        check(ms.contains("readBytesFromProcess"), "declares readBytesFromProcess");
        check(ms.contains("readCInteger"), "declares readCInteger");
        check(ms.contains("readCompKlassAddress"), "declares readCompKlassAddress");
        check(ms.contains("readCompOopAddress"), "declares readCompOopAddress");
        check(ms.contains("readCompOopHandle"), "declares readCompOopHandle");
        check(ms.contains("readJLong"), "declares readJLong");
        check(ms.contains("readOopHandle"), "declares readOopHandle");
        check(ms.contains("setMachineDescription"), "declares setMachineDescription");
        check(ms.contains("writeBytesToProcess"), "declares writeBytesToProcess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cacheSize"), "declares field cacheSize");
        check(fs.contains("remoteDebugger"), "declares field remoteDebugger");
        check(fs.contains("threadFactory"), "declares field threadFactory");
        check(fs.contains("unalignedAccessesOkay"), "declares field unalignedAccessesOkay");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.remote.RemoteDebugger"), "declares ctor(sun.jvm.hotspot.debugger.remote.RemoteDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
