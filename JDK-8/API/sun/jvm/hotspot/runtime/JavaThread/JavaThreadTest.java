/*
 * @test
 * @summary sun.jvm.hotspot.runtime.JavaThread conformance: hierarchy and declared members via reflection.
 * @run main JavaThreadTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaThreadTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.JavaThread");
        check(c.getName().equals("sun.jvm.hotspot.runtime.JavaThread"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.Thread"), "superclass sun.jvm.hotspot.runtime.Thread");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cookLastFrame"), "declares cookLastFrame");
        check(ms.contains("getAnchorField"), "declares getAnchorField");
        check(ms.contains("getBaseOfStackPointer"), "declares getBaseOfStackPointer");
        check(ms.contains("getCurrentFrameGuess"), "declares getCurrentFrameGuess");
        check(ms.contains("getCurrentParkBlocker"), "declares getCurrentParkBlocker");
        check(ms.contains("getLastFrame"), "declares getLastFrame");
        check(ms.contains("getLastFramePD"), "declares getLastFramePD");
        check(ms.contains("getLastJavaFP"), "declares getLastJavaFP");
        check(ms.contains("getLastJavaPC"), "declares getLastJavaPC");
        check(ms.contains("getLastJavaSP"), "declares getLastJavaSP");
        check(ms.contains("getLastJavaVFrame"), "declares getLastJavaVFrame");
        check(ms.contains("getLastJavaVFrameDbg"), "declares getLastJavaVFrameDbg");
        check(ms.contains("getOSThread"), "declares getOSThread");
        check(ms.contains("getStackBase"), "declares getStackBase");
        check(ms.contains("getStackBaseValue"), "declares getStackBaseValue");
        check(ms.contains("getStackSize"), "declares getStackSize");
        check(ms.contains("getThreadName"), "declares getThreadName");
        check(ms.contains("getThreadObj"), "declares getThreadObj");
        check(ms.contains("getThreadProxy"), "declares getThreadProxy");
        check(ms.contains("getThreadState"), "declares getThreadState");
        check(ms.contains("hasLastJavaFrame"), "declares hasLastJavaFrame");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isInStack"), "declares isInStack");
        check(ms.contains("isJavaThread"), "declares isJavaThread");
        check(ms.contains("isLockOwned"), "declares isLockOwned");
        check(ms.contains("lastSPDbg"), "declares lastSPDbg");
        check(ms.contains("newRegisterMap"), "declares newRegisterMap");
        check(ms.contains("next"), "declares next");
        check(ms.contains("oopsDo"), "declares oopsDo");
        check(ms.contains("printInfoOn"), "declares printInfoOn");
        check(ms.contains("printThreadID"), "declares printThreadID");
        check(ms.contains("printThreadIDOn"), "declares printThreadIDOn");
        check(ms.contains("setThreadPDAccess"), "declares setThreadPDAccess");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BLOCKED"), "declares field BLOCKED");
        check(fs.contains("BLOCKED_TRANS"), "declares field BLOCKED_TRANS");
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("IN_JAVA"), "declares field IN_JAVA");
        check(fs.contains("IN_JAVA_TRANS"), "declares field IN_JAVA_TRANS");
        check(fs.contains("IN_NATIVE"), "declares field IN_NATIVE");
        check(fs.contains("IN_NATIVE_TRANS"), "declares field IN_NATIVE_TRANS");
        check(fs.contains("IN_VM"), "declares field IN_VM");
        check(fs.contains("IN_VM_TRANS"), "declares field IN_VM_TRANS");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NEW_TRANS"), "declares field NEW_TRANS");
        check(fs.contains("UNINITIALIZED"), "declares field UNINITIALIZED");
        check(fs.contains("access"), "declares field access");
        check(fs.contains("anchorField"), "declares field anchorField");
        check(fs.contains("lastJavaPCField"), "declares field lastJavaPCField");
        check(fs.contains("lastJavaSPField"), "declares field lastJavaSPField");
        check(fs.contains("nextField"), "declares field nextField");
        check(fs.contains("osThreadField"), "declares field osThreadField");
        check(fs.contains("stackBaseField"), "declares field stackBaseField");
        check(fs.contains("stackSizeField"), "declares field stackSizeField");
        check(fs.contains("threadObjField"), "declares field threadObjField");
        check(fs.contains("threadStateField"), "declares field threadStateField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
