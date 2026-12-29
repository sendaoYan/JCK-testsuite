/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolIterator conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50SymbolIteratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50SymbolIteratorTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolIterator");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolIterator"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolEnums"), "implements sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolEnums");
        check(in.contains("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolTypes"), "implements sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolTypes");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("advanceToEntryThisSymbol"), "declares advanceToEntryThisSymbol");
        check(ms.contains("done"), "declares done");
        check(ms.contains("getBPRelName"), "declares getBPRelName");
        check(ms.contains("getBPRelOffset"), "declares getBPRelOffset");
        check(ms.contains("getBPRelType"), "declares getBPRelType");
        check(ms.contains("getBlockEnd"), "declares getBlockEnd");
        check(ms.contains("getBlockEndOffset"), "declares getBlockEndOffset");
        check(ms.contains("getBlockLength"), "declares getBlockLength");
        check(ms.contains("getBlockName"), "declares getBlockName");
        check(ms.contains("getBlockOffset"), "declares getBlockOffset");
        check(ms.contains("getBlockParent"), "declares getBlockParent");
        check(ms.contains("getBlockParentOffset"), "declares getBlockParentOffset");
        check(ms.contains("getBlockSegment"), "declares getBlockSegment");
        check(ms.contains("getChangeModel"), "declares getChangeModel");
        check(ms.contains("getChangeOffset"), "declares getChangeOffset");
        check(ms.contains("getChangeSegment"), "declares getChangeSegment");
        check(ms.contains("getCompilerFlags"), "declares getCompilerFlags");
        check(ms.contains("getCompilerTargetProcessor"), "declares getCompilerTargetProcessor");
        check(ms.contains("getComplierVersion"), "declares getComplierVersion");
        check(ms.contains("getConstantName"), "declares getConstantName");
        check(ms.contains("getConstantType"), "declares getConstantType");
        check(ms.contains("getConstantValueAsDouble"), "declares getConstantValueAsDouble");
        check(ms.contains("getConstantValueAsFloat"), "declares getConstantValueAsFloat");
        check(ms.contains("getConstantValueAsInt"), "declares getConstantValueAsInt");
        check(ms.contains("getConstantValueAsLong"), "declares getConstantValueAsLong");
        check(ms.contains("getLGDataName"), "declares getLGDataName");
        check(ms.contains("getLGDataOffset"), "declares getLGDataOffset");
        check(ms.contains("getLGDataSegment"), "declares getLGDataSegment");
        check(ms.contains("getLGDataType"), "declares getLGDataType");
        check(ms.contains("getLGProcDebugEnd"), "declares getLGProcDebugEnd");
        check(ms.contains("getLGProcDebugStart"), "declares getLGProcDebugStart");
        check(ms.contains("getLGProcEnd"), "declares getLGProcEnd");
        check(ms.contains("getLGProcEndOffset"), "declares getLGProcEndOffset");
        check(ms.contains("getLGProcFlags"), "declares getLGProcFlags");
        check(ms.contains("getLGProcLength"), "declares getLGProcLength");
        check(ms.contains("getLGProcName"), "declares getLGProcName");
        check(ms.contains("getLGProcNext"), "declares getLGProcNext");
        check(ms.contains("getLGProcNextOffset"), "declares getLGProcNextOffset");
        check(ms.contains("getLGProcOffset"), "declares getLGProcOffset");
        check(ms.contains("getLGProcParent"), "declares getLGProcParent");
        check(ms.contains("getLGProcParentOffset"), "declares getLGProcParentOffset");
        check(ms.contains("getLGProcSegment"), "declares getLGProcSegment");
        check(ms.contains("getLGProcType"), "declares getLGProcType");
        check(ms.contains("getLThreadName"), "declares getLThreadName");
        check(ms.contains("getLThreadOffset"), "declares getLThreadOffset");
        check(ms.contains("getLThreadSegment"), "declares getLThreadSegment");
        check(ms.contains("getLThreadType"), "declares getLThreadType");
        check(ms.contains("getLabelFlags"), "declares getLabelFlags");
        check(ms.contains("getLabelName"), "declares getLabelName");
        check(ms.contains("getLabelOffset"), "declares getLabelOffset");
        check(ms.contains("getLabelSegment"), "declares getLabelSegment");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getManyRegCount"), "declares getManyRegCount");
        check(ms.contains("getManyRegName"), "declares getManyRegName");
        check(ms.contains("getManyRegRegister"), "declares getManyRegRegister");
        check(ms.contains("getManyRegType"), "declares getManyRegType");
        check(ms.contains("getObjectCodeViewSignature"), "declares getObjectCodeViewSignature");
        check(ms.contains("getObjectName"), "declares getObjectName");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getRegRelName"), "declares getRegRelName");
        check(ms.contains("getRegRelOffset"), "declares getRegRelOffset");
        check(ms.contains("getRegRelRegister"), "declares getRegRelRegister");
        check(ms.contains("getRegRelType"), "declares getRegRelType");
        check(ms.contains("getRegisterEnum"), "declares getRegisterEnum");
        check(ms.contains("getRegisterSymbolName"), "declares getRegisterSymbolName");
        check(ms.contains("getRegisterSymbolType"), "declares getRegisterSymbolType");
        check(ms.contains("getReturnFlags"), "declares getReturnFlags");
        check(ms.contains("getReturnRegister"), "declares getReturnRegister");
        check(ms.contains("getReturnRegisterCount"), "declares getReturnRegisterCount");
        check(ms.contains("getReturnStyle"), "declares getReturnStyle");
        check(ms.contains("getSearchSegment"), "declares getSearchSegment");
        check(ms.contains("getSearchSymbolOffset"), "declares getSearchSymbolOffset");
        check(ms.contains("getThunkAdjustorTargetName"), "declares getThunkAdjustorTargetName");
        check(ms.contains("getThunkAdjustorThisDelta"), "declares getThunkAdjustorThisDelta");
        check(ms.contains("getThunkEnd"), "declares getThunkEnd");
        check(ms.contains("getThunkEndOffset"), "declares getThunkEndOffset");
        check(ms.contains("getThunkLength"), "declares getThunkLength");
        check(ms.contains("getThunkName"), "declares getThunkName");
        check(ms.contains("getThunkNext"), "declares getThunkNext");
        check(ms.contains("getThunkNextOffset"), "declares getThunkNextOffset");
        check(ms.contains("getThunkOffset"), "declares getThunkOffset");
        check(ms.contains("getThunkPCodeOffset"), "declares getThunkPCodeOffset");
        check(ms.contains("getThunkPCodeSegment"), "declares getThunkPCodeSegment");
        check(ms.contains("getThunkParent"), "declares getThunkParent");
        check(ms.contains("getThunkParentOffset"), "declares getThunkParentOffset");
        check(ms.contains("getThunkSegment"), "declares getThunkSegment");
        check(ms.contains("getThunkType"), "declares getThunkType");
        check(ms.contains("getThunkVCallDisplacement"), "declares getThunkVCallDisplacement");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUDTName"), "declares getUDTName");
        check(ms.contains("getUDTType"), "declares getUDTType");
        check(ms.contains("getVTableOffset"), "declares getVTableOffset");
        check(ms.contains("getVTablePath"), "declares getVTablePath");
        check(ms.contains("getVTableRoot"), "declares getVTableRoot");
        check(ms.contains("getVTableSegment"), "declares getVTableSegment");
        check(ms.contains("next"), "declares next");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
