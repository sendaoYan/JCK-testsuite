/*
 * @test
 * @summary sun.jvm.hotspot.runtime.aarch64.AARCH64Frame conformance: hierarchy and declared members via reflection.
 * @run main AARCH64FrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AARCH64FrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.aarch64.AARCH64Frame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.aarch64.AARCH64Frame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.Frame"), "superclass sun.jvm.hotspot.runtime.Frame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressOfInterpreterFrameBCX"), "declares addressOfInterpreterFrameBCX");
        check(ms.contains("addressOfInterpreterFrameCPCache"), "declares addressOfInterpreterFrameCPCache");
        check(ms.contains("addressOfInterpreterFrameExpressionStack"), "declares addressOfInterpreterFrameExpressionStack");
        check(ms.contains("addressOfInterpreterFrameLocals"), "declares addressOfInterpreterFrameLocals");
        check(ms.contains("addressOfInterpreterFrameMDX"), "declares addressOfInterpreterFrameMDX");
        check(ms.contains("addressOfInterpreterFrameMethod"), "declares addressOfInterpreterFrameMethod");
        check(ms.contains("addressOfInterpreterFrameTOS"), "declares addressOfInterpreterFrameTOS");
        check(ms.contains("addressOfInterpreterFrameTOSAt"), "declares addressOfInterpreterFrameTOSAt");
        check(ms.contains("addressOfSavedOopResult"), "declares addressOfSavedOopResult");
        check(ms.contains("addressOfSavedReceiver"), "declares addressOfSavedReceiver");
        check(ms.contains("adjustForDeopt"), "declares adjustForDeopt");
        check(ms.contains("adjustUnextendedSP"), "declares adjustUnextendedSP");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("dumpStack"), "declares dumpStack");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("frameSize"), "declares frameSize");
        check(ms.contains("getEntryFrameCallWrapper"), "declares getEntryFrameCallWrapper");
        check(ms.contains("getFP"), "declares getFP");
        check(ms.contains("getID"), "declares getID");
        check(ms.contains("getInterpreterFrameBCI"), "declares getInterpreterFrameBCI");
        check(ms.contains("getInterpreterFrameExpressionStackDirection"), "declares getInterpreterFrameExpressionStackDirection");
        check(ms.contains("getInterpreterFrameSenderSP"), "declares getInterpreterFrameSenderSP");
        check(ms.contains("getLink"), "declares getLink");
        check(ms.contains("getNativeParamAddr"), "declares getNativeParamAddr");
        check(ms.contains("getSP"), "declares getSP");
        check(ms.contains("getSenderPC"), "declares getSenderPC");
        check(ms.contains("getSenderPCAddr"), "declares getSenderPCAddr");
        check(ms.contains("getSenderSP"), "declares getSenderSP");
        check(ms.contains("getSignalNameDbg"), "declares getSignalNameDbg");
        check(ms.contains("getSignalNumberDbg"), "declares getSignalNumberDbg");
        check(ms.contains("getUnextendedSP"), "declares getUnextendedSP");
        check(ms.contains("hasSenderPD"), "declares hasSenderPD");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("interpreterFrameMonitorBegin"), "declares interpreterFrameMonitorBegin");
        check(ms.contains("interpreterFrameMonitorEnd"), "declares interpreterFrameMonitorEnd");
        check(ms.contains("interpreterFrameMonitorSize"), "declares interpreterFrameMonitorSize");
        check(ms.contains("isInterpretedFrameValid"), "declares isInterpretedFrameValid");
        check(ms.contains("isSignalHandlerFrameDbg"), "declares isSignalHandlerFrameDbg");
        check(ms.contains("sender"), "declares sender");
        check(ms.contains("senderForCompiledFrame"), "declares senderForCompiledFrame");
        check(ms.contains("senderForEntryFrame"), "declares senderForEntryFrame");
        check(ms.contains("senderForInterpreterFrame"), "declares senderForInterpreterFrame");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("updateMapWithSavedLink"), "declares updateMapWithSavedLink");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("ENTRY_FRAME_CALL_WRAPPER_OFFSET"), "declares field ENTRY_FRAME_CALL_WRAPPER_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_BCX_OFFSET"), "declares field INTERPRETER_FRAME_BCX_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_CACHE_OFFSET"), "declares field INTERPRETER_FRAME_CACHE_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_INITIAL_SP_OFFSET"), "declares field INTERPRETER_FRAME_INITIAL_SP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_LAST_SP_OFFSET"), "declares field INTERPRETER_FRAME_LAST_SP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_LOCALS_OFFSET"), "declares field INTERPRETER_FRAME_LOCALS_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_MDX_OFFSET"), "declares field INTERPRETER_FRAME_MDX_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_METHOD_OFFSET"), "declares field INTERPRETER_FRAME_METHOD_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_MIRROR_OFFSET"), "declares field INTERPRETER_FRAME_MIRROR_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_MONITOR_BLOCK_BOTTOM_OFFSET"), "declares field INTERPRETER_FRAME_MONITOR_BLOCK_BOTTOM_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_MONITOR_BLOCK_TOP_OFFSET"), "declares field INTERPRETER_FRAME_MONITOR_BLOCK_TOP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_SENDER_SP_OFFSET"), "declares field INTERPRETER_FRAME_SENDER_SP_OFFSET");
        check(fs.contains("LINK_OFFSET"), "declares field LINK_OFFSET");
        check(fs.contains("NATIVE_FRAME_INITIAL_PARAM_OFFSET"), "declares field NATIVE_FRAME_INITIAL_PARAM_OFFSET");
        check(fs.contains("RETURN_ADDR_OFFSET"), "declares field RETURN_ADDR_OFFSET");
        check(fs.contains("SENDER_SP_OFFSET"), "declares field SENDER_SP_OFFSET");
        check(fs.contains("fp"), "declares field fp");
        check(fs.contains("raw_fp"), "declares field raw_fp");
        check(fs.contains("raw_unextendedSP"), "declares field raw_unextendedSP");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
