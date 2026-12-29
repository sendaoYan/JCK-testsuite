/*
 * @test
 * @summary sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer_Stub conformance: hierarchy and declared members via reflection.
 * @run main RemoteDebuggerServer_StubTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RemoteDebuggerServer_StubTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer_Stub");
        check(c.getName().equals("sun.jvm.hotspot.debugger.remote.RemoteDebuggerServer_Stub"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.rmi.server.RemoteStub"), "superclass java.rmi.server.RemoteStub");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.rmi.Remote"), "implements java.rmi.Remote");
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
        check(ms.contains("hasConsole"), "declares hasConsole");
        check(ms.contains("lookupInProcess"), "declares lookupInProcess");
        check(ms.contains("readBytesFromProcess"), "declares readBytesFromProcess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$method_areThreadsEqual_0"), "declares field $method_areThreadsEqual_0");
        check(fs.contains("$method_consoleExecuteCommand_1"), "declares field $method_consoleExecuteCommand_1");
        check(fs.contains("$method_getCPU_2"), "declares field $method_getCPU_2");
        check(fs.contains("$method_getConsolePrompt_3"), "declares field $method_getConsolePrompt_3");
        check(fs.contains("$method_getHeapOopSize_4"), "declares field $method_getHeapOopSize_4");
        check(fs.contains("$method_getJBooleanSize_5"), "declares field $method_getJBooleanSize_5");
        check(fs.contains("$method_getJByteSize_6"), "declares field $method_getJByteSize_6");
        check(fs.contains("$method_getJCharSize_7"), "declares field $method_getJCharSize_7");
        check(fs.contains("$method_getJDoubleSize_8"), "declares field $method_getJDoubleSize_8");
        check(fs.contains("$method_getJFloatSize_9"), "declares field $method_getJFloatSize_9");
        check(fs.contains("$method_getJIntSize_10"), "declares field $method_getJIntSize_10");
        check(fs.contains("$method_getJLongSize_11"), "declares field $method_getJLongSize_11");
        check(fs.contains("$method_getJShortSize_12"), "declares field $method_getJShortSize_12");
        check(fs.contains("$method_getKlassPtrSize_13"), "declares field $method_getKlassPtrSize_13");
        check(fs.contains("$method_getMachineDescription_14"), "declares field $method_getMachineDescription_14");
        check(fs.contains("$method_getNarrowKlassBase_15"), "declares field $method_getNarrowKlassBase_15");
        check(fs.contains("$method_getNarrowKlassShift_16"), "declares field $method_getNarrowKlassShift_16");
        check(fs.contains("$method_getNarrowOopBase_17"), "declares field $method_getNarrowOopBase_17");
        check(fs.contains("$method_getNarrowOopShift_18"), "declares field $method_getNarrowOopShift_18");
        check(fs.contains("$method_getOS_19"), "declares field $method_getOS_19");
        check(fs.contains("$method_getThreadHashCode_20"), "declares field $method_getThreadHashCode_20");
        check(fs.contains("$method_getThreadIntegerRegisterSet_21"), "declares field $method_getThreadIntegerRegisterSet_21");
        check(fs.contains("$method_hasConsole_22"), "declares field $method_hasConsole_22");
        check(fs.contains("$method_lookupInProcess_23"), "declares field $method_lookupInProcess_23");
        check(fs.contains("$method_readBytesFromProcess_24"), "declares field $method_readBytesFromProcess_24");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.rmi.server.RemoteRef"), "declares ctor(java.rmi.server.RemoteRef)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
