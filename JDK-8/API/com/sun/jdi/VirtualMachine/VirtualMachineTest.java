/*
 * @test
 * @summary com.sun.jdi.VirtualMachine conformance: hierarchy and declared members via reflection.
 * @run main VirtualMachineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VirtualMachineTest {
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
        Class<?> c = load("com.sun.jdi.VirtualMachine");
        check(c.getName().equals("com.sun.jdi.VirtualMachine"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Mirror"), "implements com.sun.jdi.Mirror");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allClasses"), "declares allClasses");
        check(ms.contains("allThreads"), "declares allThreads");
        check(ms.contains("canAddMethod"), "declares canAddMethod");
        check(ms.contains("canBeModified"), "declares canBeModified");
        check(ms.contains("canForceEarlyReturn"), "declares canForceEarlyReturn");
        check(ms.contains("canGetBytecodes"), "declares canGetBytecodes");
        check(ms.contains("canGetClassFileVersion"), "declares canGetClassFileVersion");
        check(ms.contains("canGetConstantPool"), "declares canGetConstantPool");
        check(ms.contains("canGetCurrentContendedMonitor"), "declares canGetCurrentContendedMonitor");
        check(ms.contains("canGetInstanceInfo"), "declares canGetInstanceInfo");
        check(ms.contains("canGetMethodReturnValues"), "declares canGetMethodReturnValues");
        check(ms.contains("canGetMonitorFrameInfo"), "declares canGetMonitorFrameInfo");
        check(ms.contains("canGetMonitorInfo"), "declares canGetMonitorInfo");
        check(ms.contains("canGetOwnedMonitorInfo"), "declares canGetOwnedMonitorInfo");
        check(ms.contains("canGetSourceDebugExtension"), "declares canGetSourceDebugExtension");
        check(ms.contains("canGetSyntheticAttribute"), "declares canGetSyntheticAttribute");
        check(ms.contains("canPopFrames"), "declares canPopFrames");
        check(ms.contains("canRedefineClasses"), "declares canRedefineClasses");
        check(ms.contains("canRequestMonitorEvents"), "declares canRequestMonitorEvents");
        check(ms.contains("canRequestVMDeathEvent"), "declares canRequestVMDeathEvent");
        check(ms.contains("canUnrestrictedlyRedefineClasses"), "declares canUnrestrictedlyRedefineClasses");
        check(ms.contains("canUseInstanceFilters"), "declares canUseInstanceFilters");
        check(ms.contains("canUseSourceNameFilters"), "declares canUseSourceNameFilters");
        check(ms.contains("canWatchFieldAccess"), "declares canWatchFieldAccess");
        check(ms.contains("canWatchFieldModification"), "declares canWatchFieldModification");
        check(ms.contains("classesByName"), "declares classesByName");
        check(ms.contains("description"), "declares description");
        check(ms.contains("dispose"), "declares dispose");
        check(ms.contains("eventQueue"), "declares eventQueue");
        check(ms.contains("eventRequestManager"), "declares eventRequestManager");
        check(ms.contains("exit"), "declares exit");
        check(ms.contains("getDefaultStratum"), "declares getDefaultStratum");
        check(ms.contains("instanceCounts"), "declares instanceCounts");
        check(ms.contains("mirrorOf"), "declares mirrorOf");
        check(ms.contains("mirrorOfVoid"), "declares mirrorOfVoid");
        check(ms.contains("name"), "declares name");
        check(ms.contains("process"), "declares process");
        check(ms.contains("redefineClasses"), "declares redefineClasses");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("setDebugTraceMode"), "declares setDebugTraceMode");
        check(ms.contains("setDefaultStratum"), "declares setDefaultStratum");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("topLevelThreadGroups"), "declares topLevelThreadGroups");
        check(ms.contains("version"), "declares version");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("TRACE_ALL"), "declares field TRACE_ALL");
        check(fs.contains("TRACE_EVENTS"), "declares field TRACE_EVENTS");
        check(fs.contains("TRACE_NONE"), "declares field TRACE_NONE");
        check(fs.contains("TRACE_OBJREFS"), "declares field TRACE_OBJREFS");
        check(fs.contains("TRACE_RECEIVES"), "declares field TRACE_RECEIVES");
        check(fs.contains("TRACE_REFTYPES"), "declares field TRACE_REFTYPES");
        check(fs.contains("TRACE_SENDS"), "declares field TRACE_SENDS");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
