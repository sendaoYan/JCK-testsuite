/*
 * @test
 * @summary sun.jvm.hotspot.HSDB conformance: hierarchy and declared members via reflection.
 * @run main HSDBTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HSDBTest {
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
        Class<?> c = load("sun.jvm.hotspot.HSDB");
        check(c.getName().equals("sun.jvm.hotspot.HSDB"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.ui.ObjectHistogramPanel$Listener"), "implements sun.jvm.hotspot.ui.ObjectHistogramPanel$Listener");
        check(in.contains("sun.jvm.hotspot.ui.SAListener"), "implements sun.jvm.hotspot.ui.SAListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("connect"), "declares connect");
        check(ms.contains("createMenuItem"), "declares createMenuItem");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("detachDebugger"), "declares detachDebugger");
        check(ms.contains("doHeapIteration"), "declares doHeapIteration");
        check(ms.contains("doUsage"), "declares doUsage");
        check(ms.contains("dumpStack"), "declares dumpStack");
        check(ms.contains("fireComputeReversePtrs"), "declares fireComputeReversePtrs");
        check(ms.contains("formatMessage"), "declares formatMessage");
        check(ms.contains("getLastJavaVFrame"), "declares getLastJavaVFrame");
        check(ms.contains("main"), "declares main");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setMenuItemsEnabled"), "declares setMenuItemsEnabled");
        check(ms.contains("showAttachDialog"), "declares showAttachDialog");
        check(ms.contains("showClassBrowser"), "declares showClassBrowser");
        check(ms.contains("showCodeViewer"), "declares showCodeViewer");
        check(ms.contains("showCommandLineFlags"), "declares showCommandLineFlags");
        check(ms.contains("showConnectDialog"), "declares showConnectDialog");
        check(ms.contains("showConsole"), "declares showConsole");
        check(ms.contains("showDeadlockDetectionPanel"), "declares showDeadlockDetectionPanel");
        check(ms.contains("showDebuggerConsole"), "declares showDebuggerConsole");
        check(ms.contains("showFindByQueryPanel"), "declares showFindByQueryPanel");
        check(ms.contains("showFindInCodeCachePanel"), "declares showFindInCodeCachePanel");
        check(ms.contains("showFindInHeapPanel"), "declares showFindInHeapPanel");
        check(ms.contains("showFindPanel"), "declares showFindPanel");
        check(ms.contains("showHeapParametersPanel"), "declares showHeapParametersPanel");
        check(ms.contains("showInspector"), "declares showInspector");
        check(ms.contains("showJavaStackTrace"), "declares showJavaStackTrace");
        check(ms.contains("showLiveness"), "declares showLiveness");
        check(ms.contains("showMemoryViewer"), "declares showMemoryViewer");
        check(ms.contains("showMonitorCacheDumpPanel"), "declares showMonitorCacheDumpPanel");
        check(ms.contains("showObjectHistogram"), "declares showObjectHistogram");
        check(ms.contains("showObjectsOfType"), "declares showObjectsOfType");
        check(ms.contains("showOpenCoreFileDialog"), "declares showOpenCoreFileDialog");
        check(ms.contains("showPanel"), "declares showPanel");
        check(ms.contains("showSystemProperties"), "declares showSystemProperties");
        check(ms.contains("showThreadInfo"), "declares showThreadInfo");
        check(ms.contains("showThreadOopInspector"), "declares showThreadOopInspector");
        check(ms.contains("showThreadStackMemory"), "declares showThreadStackMemory");
        check(ms.contains("showThreadsDialog"), "declares showThreadsDialog");
        check(ms.contains("showVMVersion"), "declares showVMVersion");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("agent"), "declares field agent");
        check(fs.contains("argError"), "declares field argError");
        check(fs.contains("attachMenuItems"), "declares field attachMenuItems");
        check(fs.contains("attachWaitDialog"), "declares field attachWaitDialog");
        check(fs.contains("attached"), "declares field attached");
        check(fs.contains("computeRevPtrsMenuItem"), "declares field computeRevPtrsMenuItem");
        check(fs.contains("consoleFrame"), "declares field consoleFrame");
        check(fs.contains("coreFilename"), "declares field coreFilename");
        check(fs.contains("desktop"), "declares field desktop");
        check(fs.contains("detachMenuItems"), "declares field detachMenuItems");
        check(fs.contains("execPath"), "declares field execPath");
        check(fs.contains("frame"), "declares field frame");
        check(fs.contains("jvmDebugger"), "declares field jvmDebugger");
        check(fs.contains("pid"), "declares field pid");
        check(fs.contains("pidText"), "declares field pidText");
        check(fs.contains("showDbgConsoleMenuItem"), "declares field showDbgConsoleMenuItem");
        check(fs.contains("threadsFrame"), "declares field threadsFrame");
        check(fs.contains("toolsMenu"), "declares field toolsMenu");
        check(fs.contains("workerThread"), "declares field workerThread");
        check(hasCtor(c, "[Ljava.lang.String;"), "declares ctor([Ljava.lang.String;)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.JVMDebugger"), "declares ctor(sun.jvm.hotspot.debugger.JVMDebugger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
