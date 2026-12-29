/*
 * @test
 * @summary sun.jvm.hotspot.runtime.Thread conformance: hierarchy and declared members via reflection.
 * @run main ThreadTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ThreadTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.Thread");
        check(c.getName().equals("sun.jvm.hotspot.runtime.Thread"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("activeHandles"), "declares activeHandles");
        check(ms.contains("allocatedBytes"), "declares allocatedBytes");
        check(ms.contains("getCurrentPendingMonitor"), "declares getCurrentPendingMonitor");
        check(ms.contains("getCurrentWaitingMonitor"), "declares getCurrentWaitingMonitor");
        check(ms.contains("hasAsyncException"), "declares hasAsyncException");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isAnySuspended"), "declares isAnySuspended");
        check(ms.contains("isBeingExtSuspended"), "declares isBeingExtSuspended");
        check(ms.contains("isCompilerThread"), "declares isCompilerThread");
        check(ms.contains("isConcurrentMarkSweepThread"), "declares isConcurrentMarkSweepThread");
        check(ms.contains("isExtSuspended"), "declares isExtSuspended");
        check(ms.contains("isExternalSuspend"), "declares isExternalSuspend");
        check(ms.contains("isHiddenFromExternalView"), "declares isHiddenFromExternalView");
        check(ms.contains("isInStack"), "declares isInStack");
        check(ms.contains("isJavaThread"), "declares isJavaThread");
        check(ms.contains("isJvmtiAgentThread"), "declares isJvmtiAgentThread");
        check(ms.contains("isLockOwned"), "declares isLockOwned");
        check(ms.contains("isServiceThread"), "declares isServiceThread");
        check(ms.contains("isVMThread"), "declares isVMThread");
        check(ms.contains("isWatcherThread"), "declares isWatcherThread");
        check(ms.contains("oopsDo"), "declares oopsDo");
        check(ms.contains("suspendFlags"), "declares suspendFlags");
        check(ms.contains("threadObjectAddress"), "declares threadObjectAddress");
        check(ms.contains("tlab"), "declares tlab");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EXTERNAL_SUSPEND"), "declares field EXTERNAL_SUSPEND");
        check(fs.contains("EXT_SUSPENDED"), "declares field EXT_SUSPENDED");
        check(fs.contains("HAS_ASYNC_EXCEPTION"), "declares field HAS_ASYNC_EXCEPTION");
        check(fs.contains("activeHandlesField"), "declares field activeHandlesField");
        check(fs.contains("allocatedBytesField"), "declares field allocatedBytesField");
        check(fs.contains("currentPendingMonitorField"), "declares field currentPendingMonitorField");
        check(fs.contains("currentWaitingMonitorField"), "declares field currentWaitingMonitorField");
        check(fs.contains("suspendFlagsField"), "declares field suspendFlagsField");
        check(fs.contains("tlabFieldOffset"), "declares field tlabFieldOffset");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
