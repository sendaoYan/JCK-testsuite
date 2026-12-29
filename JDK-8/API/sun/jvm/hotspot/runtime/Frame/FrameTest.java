/*
 * @test
 * @summary sun.jvm.hotspot.runtime.Frame conformance: hierarchy and declared members via reflection.
 * @run main FrameTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FrameTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.Frame");
        check(c.getName().equals("sun.jvm.hotspot.runtime.Frame"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressOfInterpreterFrameCPCache"), "declares addressOfInterpreterFrameCPCache");
        check(ms.contains("addressOfInterpreterFrameExpressionStack"), "declares addressOfInterpreterFrameExpressionStack");
        check(ms.contains("addressOfInterpreterFrameExpressionStackSlot"), "declares addressOfInterpreterFrameExpressionStackSlot");
        check(ms.contains("addressOfInterpreterFrameLocal"), "declares addressOfInterpreterFrameLocal");
        check(ms.contains("addressOfInterpreterFrameLocals"), "declares addressOfInterpreterFrameLocals");
        check(ms.contains("addressOfInterpreterFrameMethod"), "declares addressOfInterpreterFrameMethod");
        check(ms.contains("addressOfInterpreterFrameTOS"), "declares addressOfInterpreterFrameTOS");
        check(ms.contains("addressOfInterpreterFrameTOSAt"), "declares addressOfInterpreterFrameTOSAt");
        check(ms.contains("addressOfSavedOopResult"), "declares addressOfSavedOopResult");
        check(ms.contains("addressOfSavedReceiver"), "declares addressOfSavedReceiver");
        check(ms.contains("addressOfStackSlot"), "declares addressOfStackSlot");
        check(ms.contains("bcpToBci"), "declares bcpToBci");
        check(ms.contains("canBeDeoptimized"), "declares canBeDeoptimized");
        check(ms.contains("cb"), "declares cb");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("entryFrameIsFirst"), "declares entryFrameIsFirst");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("frameSize"), "declares frameSize");
        check(ms.contains("getEntryFrameCallWrapper"), "declares getEntryFrameCallWrapper");
        check(ms.contains("getFP"), "declares getFP");
        check(ms.contains("getID"), "declares getID");
        check(ms.contains("getIntAt"), "declares getIntAt");
        check(ms.contains("getInterpreterFrameBCI"), "declares getInterpreterFrameBCI");
        check(ms.contains("getInterpreterFrameCPCache"), "declares getInterpreterFrameCPCache");
        check(ms.contains("getInterpreterFrameExpressionStackDirection"), "declares getInterpreterFrameExpressionStackDirection");
        check(ms.contains("getInterpreterFrameExpressionStackSize"), "declares getInterpreterFrameExpressionStackSize");
        check(ms.contains("getInterpreterFrameMethod"), "declares getInterpreterFrameMethod");
        check(ms.contains("getInterpreterFrameSenderSP"), "declares getInterpreterFrameSenderSP");
        check(ms.contains("getLink"), "declares getLink");
        check(ms.contains("getOopHandleAt"), "declares getOopHandleAt");
        check(ms.contains("getPC"), "declares getPC");
        check(ms.contains("getSP"), "declares getSP");
        check(ms.contains("getSavedOopResult"), "declares getSavedOopResult");
        check(ms.contains("getSavedReceiver"), "declares getSavedReceiver");
        check(ms.contains("getSenderPC"), "declares getSenderPC");
        check(ms.contains("getSenderSP"), "declares getSenderSP");
        check(ms.contains("getSignalNameDbg"), "declares getSignalNameDbg");
        check(ms.contains("getSignalNumberDbg"), "declares getSignalNumberDbg");
        check(ms.contains("getUnextendedSP"), "declares getUnextendedSP");
        check(ms.contains("hasSenderPD"), "declares hasSenderPD");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("interpreterFrameMonitorBegin"), "declares interpreterFrameMonitorBegin");
        check(ms.contains("interpreterFrameMonitorEnd"), "declares interpreterFrameMonitorEnd");
        check(ms.contains("interpreterFrameMonitorSize"), "declares interpreterFrameMonitorSize");
        check(ms.contains("interpreterFramePrintOn"), "declares interpreterFramePrintOn");
        check(ms.contains("isCompiledFrame"), "declares isCompiledFrame");
        check(ms.contains("isDeoptimized"), "declares isDeoptimized");
        check(ms.contains("isEntryFrame"), "declares isEntryFrame");
        check(ms.contains("isFirstFrame"), "declares isFirstFrame");
        check(ms.contains("isFirstJavaFrame"), "declares isFirstJavaFrame");
        check(ms.contains("isInterpretedFrame"), "declares isInterpretedFrame");
        check(ms.contains("isInterpretedFrameValid"), "declares isInterpretedFrameValid");
        check(ms.contains("isJavaFrame"), "declares isJavaFrame");
        check(ms.contains("isNativeFrame"), "declares isNativeFrame");
        check(ms.contains("isRuntimeFrame"), "declares isRuntimeFrame");
        check(ms.contains("isSignalHandlerFrameDbg"), "declares isSignalHandlerFrameDbg");
        check(ms.contains("nextMonitorInInterpreterFrame"), "declares nextMonitorInInterpreterFrame");
        check(ms.contains("oopMapRegToLocation"), "declares oopMapRegToLocation");
        check(ms.contains("oopsCodeBlobDo"), "declares oopsCodeBlobDo");
        check(ms.contains("oopsDo"), "declares oopsDo");
        check(ms.contains("oopsEntryDo"), "declares oopsEntryDo");
        check(ms.contains("oopsInterpretedArgumentsDo"), "declares oopsInterpretedArgumentsDo");
        check(ms.contains("oopsInterpretedDo"), "declares oopsInterpretedDo");
        check(ms.contains("pcReturnOffset"), "declares pcReturnOffset");
        check(ms.contains("previousMonitorInInterpreterFrame"), "declares previousMonitorInInterpreterFrame");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("printValue"), "declares printValue");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("realSender"), "declares realSender");
        check(ms.contains("sender"), "declares sender");
        check(ms.contains("setPC"), "declares setPC");
        check(ms.contains("shouldBeDeoptimized"), "declares shouldBeDeoptimized");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ConstMethodSize"), "declares field ConstMethodSize");
        check(fs.contains("deoptimized"), "declares field deoptimized");
        check(fs.contains("pc"), "declares field pc");
        check(fs.contains("pcReturnOffset"), "declares field pcReturnOffset");
        check(fs.contains("raw_sp"), "declares field raw_sp");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
