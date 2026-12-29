/*
 * @test
 * @summary sun.jvm.hotspot.debugger.proc.ProcDebuggerLocal conformance: hierarchy and declared members via reflection.
 * @run main ProcDebuggerLocalTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProcDebuggerLocalTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.proc.ProcDebuggerLocal");
        check(c.getName().equals("sun.jvm.hotspot.debugger.proc.ProcDebuggerLocal"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.debugger.DebuggerBase"), "superclass sun.jvm.hotspot.debugger.DebuggerBase");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.proc.ProcDebugger"), "implements sun.jvm.hotspot.debugger.proc.ProcDebugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressValueToString"), "declares addressValueToString");
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("attach0"), "declares attach0");
        check(ms.contains("checkAttached"), "declares checkAttached");
        check(ms.contains("clearCacheFields"), "declares clearCacheFields");
        check(ms.contains("consoleExecuteCommand"), "declares consoleExecuteCommand");
        check(ms.contains("createClosestSymbol"), "declares createClosestSymbol");
        check(ms.contains("createLoadObject"), "declares createLoadObject");
        check(ms.contains("createSenderFrame"), "declares createSenderFrame");
        check(ms.contains("demangle"), "declares demangle");
        check(ms.contains("demangle0"), "declares demangle0");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("detach0"), "declares detach0");
        check(ms.contains("fillCFrameList0"), "declares fillCFrameList0");
        check(ms.contains("fillLoadObjectList0"), "declares fillLoadObjectList0");
        check(ms.contains("fillThreadList0"), "declares fillThreadList0");
        check(ms.contains("findDSOByName"), "declares findDSOByName");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getCDebugger"), "declares getCDebugger");
        check(ms.contains("getCPU"), "declares getCPU");
        check(ms.contains("getConsolePrompt"), "declares getConsolePrompt");
        check(ms.contains("getLoadObjectList"), "declares getLoadObjectList");
        check(ms.contains("getMachineDescription"), "declares getMachineDescription");
        check(ms.contains("getOS"), "declares getOS");
        check(ms.contains("getPageSize"), "declares getPageSize");
        check(ms.contains("getPageSize0"), "declares getPageSize0");
        check(ms.contains("getProcessList"), "declares getProcessList");
        check(ms.contains("getRemoteProcessAddressSize"), "declares getRemoteProcessAddressSize");
        check(ms.contains("getRemoteProcessAddressSize0"), "declares getRemoteProcessAddressSize0");
        check(ms.contains("getThreadForIdentifierAddress"), "declares getThreadForIdentifierAddress");
        check(ms.contains("getThreadForThreadId"), "declares getThreadForThreadId");
        check(ms.contains("getThreadIntegerRegisterSet"), "declares getThreadIntegerRegisterSet");
        check(ms.contains("getThreadIntegerRegisterSet0"), "declares getThreadIntegerRegisterSet0");
        check(ms.contains("getThreadList"), "declares getThreadList");
        check(ms.contains("hasConsole"), "declares hasConsole");
        check(ms.contains("hasProcessList"), "declares hasProcessList");
        check(ms.contains("initIDs"), "declares initIDs");
        check(ms.contains("isSuspended"), "declares isSuspended");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("lookupByAddress0"), "declares lookupByAddress0");
        check(ms.contains("lookupByName"), "declares lookupByName");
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
        check(ms.contains("reresolveLoadObjects"), "declares reresolveLoadObjects");
        check(ms.contains("resetNativePointers"), "declares resetNativePointers");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("resume0"), "declares resume0");
        check(ms.contains("setMachineDescription"), "declares setMachineDescription");
        check(ms.contains("sortLoadObjects"), "declares sortLoadObjects");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("suspend0"), "declares suspend0");
        check(ms.contains("topFrameForThread"), "declares topFrameForThread");
        check(ms.contains("updateLoadObjectCache"), "declares updateLoadObjectCache");
        check(ms.contains("writeBytesToProcess"), "declares writeBytesToProcess");
        check(ms.contains("writeBytesToProcess0"), "declares writeBytesToProcess0");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attached"), "declares field attached");
        check(fs.contains("cacheSize"), "declares field cacheSize");
        check(fs.contains("cdbg"), "declares field cdbg");
        check(fs.contains("classes_jsa_fd"), "declares field classes_jsa_fd");
        check(fs.contains("fpRegIndex"), "declares field fpRegIndex");
        check(fs.contains("isCore"), "declares field isCore");
        check(fs.contains("libthread_db_handle"), "declares field libthread_db_handle");
        check(fs.contains("loadObjectCache"), "declares field loadObjectCache");
        check(fs.contains("loadObjectComparator"), "declares field loadObjectComparator");
        check(fs.contains("loadObjects"), "declares field loadObjects");
        check(fs.contains("nameToDsoMap"), "declares field nameToDsoMap");
        check(fs.contains("p_file_map_header"), "declares field p_file_map_header");
        check(fs.contains("p_ps_prochandle"), "declares field p_ps_prochandle");
        check(fs.contains("p_td_init"), "declares field p_td_init");
        check(fs.contains("p_td_ta_delete"), "declares field p_td_ta_delete");
        check(fs.contains("p_td_ta_map_id2thr"), "declares field p_td_ta_map_id2thr");
        check(fs.contains("p_td_ta_new"), "declares field p_td_ta_new");
        check(fs.contains("p_td_ta_thr_iter"), "declares field p_td_ta_thr_iter");
        check(fs.contains("p_td_thr_get_info"), "declares field p_td_thr_get_info");
        check(fs.contains("p_td_thr_getgregs"), "declares field p_td_thr_getgregs");
        check(fs.contains("p_td_thragent_t"), "declares field p_td_thragent_t");
        check(fs.contains("pcRegIndex"), "declares field pcRegIndex");
        check(fs.contains("suspended"), "declares field suspended");
        check(fs.contains("threadFactory"), "declares field threadFactory");
        check(fs.contains("threadListCache"), "declares field threadListCache");
        check(fs.contains("topFrameCache"), "declares field topFrameCache");
        check(fs.contains("unalignedAccessesOkay"), "declares field unalignedAccessesOkay");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.MachineDescription", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.MachineDescription,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
