/*
 * @test
 * @summary sun.jvm.hotspot.runtime.sparc.SPARCFrame conformance: hierarchy and declared members via reflection.
 * @run main SPARCFrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SPARCFrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.sparc.SPARCFrame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.sparc.SPARCFrame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.Frame"), "superclass sun.jvm.hotspot.runtime.Frame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressOfFPSlot"), "declares addressOfFPSlot");
        check(ms.contains("addressOfI0"), "declares addressOfI0");
        check(ms.contains("addressOfI7"), "declares addressOfI7");
        check(ms.contains("addressOfInterpreterFrameBCX"), "declares addressOfInterpreterFrameBCX");
        check(ms.contains("addressOfInterpreterFrameCPCache"), "declares addressOfInterpreterFrameCPCache");
        check(ms.contains("addressOfInterpreterFrameExpressionStack"), "declares addressOfInterpreterFrameExpressionStack");
        check(ms.contains("addressOfInterpreterFrameLocals"), "declares addressOfInterpreterFrameLocals");
        check(ms.contains("addressOfInterpreterFrameMethod"), "declares addressOfInterpreterFrameMethod");
        check(ms.contains("addressOfInterpreterFrameMonitors"), "declares addressOfInterpreterFrameMonitors");
        check(ms.contains("addressOfInterpreterFrameTOS"), "declares addressOfInterpreterFrameTOS");
        check(ms.contains("addressOfInterpreterFrameTOSAt"), "declares addressOfInterpreterFrameTOSAt");
        check(ms.contains("addressOfO0"), "declares addressOfO0");
        check(ms.contains("addressOfO7"), "declares addressOfO7");
        check(ms.contains("addressOfSavedOopResult"), "declares addressOfSavedOopResult");
        check(ms.contains("addressOfSavedReceiver"), "declares addressOfSavedReceiver");
        check(ms.contains("addressesEqual"), "declares addressesEqual");
        check(ms.contains("afterSave"), "declares afterSave");
        check(ms.contains("biasSP"), "declares biasSP");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("findYoungerSP"), "declares findYoungerSP");
        check(ms.contains("frameSize"), "declares frameSize");
        check(ms.contains("getEntryFrameCallWrapper"), "declares getEntryFrameCallWrapper");
        check(ms.contains("getFP"), "declares getFP");
        check(ms.contains("getID"), "declares getID");
        check(ms.contains("getInterpreterFrameBCI"), "declares getInterpreterFrameBCI");
        check(ms.contains("getInterpreterFrameExpressionStackDirection"), "declares getInterpreterFrameExpressionStackDirection");
        check(ms.contains("getInterpreterFrameSenderSP"), "declares getInterpreterFrameSenderSP");
        check(ms.contains("getLink"), "declares getLink");
        check(ms.contains("getMContextAreaOffsetInUContext"), "declares getMContextAreaOffsetInUContext");
        check(ms.contains("getNextYoungerSP"), "declares getNextYoungerSP");
        check(ms.contains("getNextYoungerSPOrNull"), "declares getNextYoungerSPOrNull");
        check(ms.contains("getSP"), "declares getSP");
        check(ms.contains("getSenderPC"), "declares getSenderPC");
        check(ms.contains("getSenderSP"), "declares getSenderSP");
        check(ms.contains("getSignalNameDbg"), "declares getSignalNameDbg");
        check(ms.contains("getSignalNumberDbg"), "declares getSignalNumberDbg");
        check(ms.contains("getUContextOffset"), "declares getUContextOffset");
        check(ms.contains("getUnextendedSP"), "declares getUnextendedSP");
        check(ms.contains("getYoungerSP"), "declares getYoungerSP");
        check(ms.contains("hasSenderPD"), "declares hasSenderPD");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("interpreterFrameMonitorBegin"), "declares interpreterFrameMonitorBegin");
        check(ms.contains("interpreterFrameMonitorEnd"), "declares interpreterFrameMonitorEnd");
        check(ms.contains("interpreterFrameMonitorSize"), "declares interpreterFrameMonitorSize");
        check(ms.contains("isInterpretedFrameValid"), "declares isInterpretedFrameValid");
        check(ms.contains("isSignalHandlerFrameDbg"), "declares isSignalHandlerFrameDbg");
        check(ms.contains("sender"), "declares sender");
        check(ms.contains("senderForEntryFrame"), "declares senderForEntryFrame");
        check(ms.contains("spIsValid"), "declares spIsValid");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("unBiasSP"), "declares unBiasSP");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CALLEE_AGGREGATE_RETURN_POINTER_SP_OFFSET"), "declares field CALLEE_AGGREGATE_RETURN_POINTER_SP_OFFSET");
        check(fs.contains("CALLEE_AGGREGATE_RETURN_POINTER_WORDS"), "declares field CALLEE_AGGREGATE_RETURN_POINTER_WORDS");
        check(fs.contains("CALLEE_REGISTER_ARGUMENT_SAVE_AREA_SP_OFFSET"), "declares field CALLEE_REGISTER_ARGUMENT_SAVE_AREA_SP_OFFSET");
        check(fs.contains("CALLEE_REGISTER_ARGUMENT_SAVE_AREA_WORDS"), "declares field CALLEE_REGISTER_ARGUMENT_SAVE_AREA_WORDS");
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("INTERPRETER_FRAME_D_SCRATCH_FP_OFFSET"), "declares field INTERPRETER_FRAME_D_SCRATCH_FP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_EXTRA_OUTGOING_ARGUMENT_WORDS"), "declares field INTERPRETER_FRAME_EXTRA_OUTGOING_ARGUMENT_WORDS");
        check(fs.contains("INTERPRETER_FRAME_L_SCRATCH_FP_OFFSET"), "declares field INTERPRETER_FRAME_L_SCRATCH_FP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_MIRROR_OFFSET"), "declares field INTERPRETER_FRAME_MIRROR_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_PADDING_OFFSET"), "declares field INTERPRETER_FRAME_PADDING_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_VM_LOCALS_FP_OFFSET"), "declares field INTERPRETER_FRAME_VM_LOCALS_FP_OFFSET");
        check(fs.contains("INTERPRETER_FRAME_VM_LOCAL_WORDS"), "declares field INTERPRETER_FRAME_VM_LOCAL_WORDS");
        check(fs.contains("MEMORY_PARAMETER_WORD_SP_OFFSET"), "declares field MEMORY_PARAMETER_WORD_SP_OFFSET");
        check(fs.contains("PC_RETURN_OFFSET"), "declares field PC_RETURN_OFFSET");
        check(fs.contains("REGISTER_SAVE_WORDS"), "declares field REGISTER_SAVE_WORDS");
        check(fs.contains("REGISTER_SAVE_WORDS_SP_OFFSET"), "declares field REGISTER_SAVE_WORDS_SP_OFFSET");
        check(fs.contains("VARARGS_OFFSET"), "declares field VARARGS_OFFSET");
        check(fs.contains("WORDS_PER_LONG"), "declares field WORDS_PER_LONG");
        check(fs.contains("interpreterSPAdjustmentOffset"), "declares field interpreterSPAdjustmentOffset");
        check(fs.contains("raw_youngerSP"), "declares field raw_youngerSP");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "sun.jvm.hotspot.debugger.Address", "boolean"), "declares ctor(sun.jvm.hotspot.debugger.Address,sun.jvm.hotspot.debugger.Address,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
