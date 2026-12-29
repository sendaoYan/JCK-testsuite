/*
 * @test
 * @summary sun.jvm.hotspot.debugger.bsd.BsdDebuggerLocal conformance: hierarchy and declared members via reflection.
 * @run main BsdDebuggerLocalTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BsdDebuggerLocalTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.bsd.BsdDebuggerLocal");
        check(c.getName().equals("sun.jvm.hotspot.debugger.bsd.BsdDebuggerLocal"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.DebuggerBase"), "superclass sun.jvm.hotspot.debugger.DebuggerBase");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.bsd.BsdDebugger"), "implements sun.jvm.hotspot.debugger.bsd.BsdDebugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressValueToString"), "declares addressValueToString");
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("attach0"), "declares attach0");
        check(ms.contains("checkAttached"), "declares checkAttached");
        check(ms.contains("consoleExecuteCommand"), "declares consoleExecuteCommand");
        check(ms.contains("createClosestSymbol"), "declares createClosestSymbol");
        check(ms.contains("createLoadObject"), "declares createLoadObject");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("detach0"), "declares detach0");
        check(ms.contains("findABIVersion"), "declares findABIVersion");
        check(ms.contains("getAddressSize"), "declares getAddressSize");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getCDebugger"), "declares getCDebugger");
        check(ms.contains("getCPU"), "declares getCPU");
        check(ms.contains("getConsolePrompt"), "declares getConsolePrompt");
        check(ms.contains("getJavaThreadsInfo"), "declares getJavaThreadsInfo");
        check(ms.contains("getLoadObjectList"), "declares getLoadObjectList");
        check(ms.contains("getMachineDescription"), "declares getMachineDescription");
        check(ms.contains("getOS"), "declares getOS");
        check(ms.contains("getProcessList"), "declares getProcessList");
        check(ms.contains("getThreadForIdentifierAddress"), "declares getThreadForIdentifierAddress");
        check(ms.contains("getThreadForThreadId"), "declares getThreadForThreadId");
        check(ms.contains("getThreadIntegerRegisterSet"), "declares getThreadIntegerRegisterSet");
        check(ms.contains("getThreadIntegerRegisterSet0"), "declares getThreadIntegerRegisterSet0");
        check(ms.contains("getThreadList"), "declares getThreadList");
        check(ms.contains("handleGCC32ABI"), "declares handleGCC32ABI");
        check(ms.contains("hasConsole"), "declares hasConsole");
        check(ms.contains("hasProcessList"), "declares hasProcessList");
        check(ms.contains("init0"), "declares init0");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupByAddress0"), "declares lookupByAddress0");
        check(ms.contains("lookupByName0"), "declares lookupByName0");
        check(ms.contains("lookupOop"), "declares lookupOop");
        check(ms.contains("newAddress"), "declares newAddress");
        check(ms.contains("parseAddress"), "declares parseAddress");
        check(ms.contains("readAddress"), "declares readAddress");
        check(ms.contains("readBytesFromProcess"), "declares readBytesFromProcess");
        check(ms.contains("readBytesFromProcess0"), "declares readBytesFromProcess0");
        check(ms.contains("readCInteger"), "declares readCInteger");
        check(ms.contains("readCompKlassAddress"), "declares readCompKlassAddress");
        check(ms.contains("readCompOopAddress"), "declares readCompOopAddress");
        check(ms.contains("readCompOopHandle"), "declares readCompOopHandle");
        check(ms.contains("readJLong"), "declares readJLong");
        check(ms.contains("readOopHandle"), "declares readOopHandle");
        check(ms.contains("requireAttach"), "declares requireAttach");
        check(ms.contains("writeBytesToProcess"), "declares writeBytesToProcess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attached"), "declares field attached");
        check(fs.contains("cdbg"), "declares field cdbg");
        check(fs.contains("isCore"), "declares field isCore");
        check(fs.contains("isDarwin"), "declares field isDarwin");
        check(fs.contains("loadObjectList"), "declares field loadObjectList");
        check(fs.contains("p_ps_prochandle"), "declares field p_ps_prochandle");
        check(fs.contains("symbolicator"), "declares field symbolicator");
        check(fs.contains("task"), "declares field task");
        check(fs.contains("threadList"), "declares field threadList");
        check(fs.contains("useGCC32ABI"), "declares field useGCC32ABI");
        check(fs.contains("workerThread"), "declares field workerThread");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.MachineDescription", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.MachineDescription,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
