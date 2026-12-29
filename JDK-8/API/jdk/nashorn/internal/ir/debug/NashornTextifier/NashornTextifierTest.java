/*
 * @test
 * @summary jdk.nashorn.internal.ir.debug.NashornTextifier conformance: hierarchy and declared members via reflection.
 * @run main NashornTextifierTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornTextifierTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.debug.NashornTextifier");
        check(c.getName().equals("jdk.nashorn.internal.ir.debug.NashornTextifier"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.internal.org.objectweb.asm.util.Printer"), "superclass jdk.internal.org.objectweb.asm.util.Printer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addText"), "declares addText");
        check(ms.contains("appendAccess"), "declares appendAccess");
        check(ms.contains("appendDescriptor"), "declares appendDescriptor");
        check(ms.contains("appendFrameTypes"), "declares appendFrameTypes");
        check(ms.contains("appendHandle"), "declares appendHandle");
        check(ms.contains("appendLabel"), "declares appendLabel");
        check(ms.contains("appendOpcode"), "declares appendOpcode");
        check(ms.contains("appendShortDescriptor"), "declares appendShortDescriptor");
        check(ms.contains("appendStr"), "declares appendStr");
        check(ms.contains("checkNoFallThru"), "declares checkNoFallThru");
        check(ms.contains("createNashornTextifier"), "declares createNashornTextifier");
        check(ms.contains("getNextLabel"), "declares getNextLabel");
        check(ms.contains("noFallThru"), "declares noFallThru");
        check(ms.contains("printToDir"), "declares printToDir");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("visitAnnotation"), "declares visitAnnotation");
        check(ms.contains("visitAnnotationDefault"), "declares visitAnnotationDefault");
        check(ms.contains("visitAnnotationEnd"), "declares visitAnnotationEnd");
        check(ms.contains("visitArray"), "declares visitArray");
        check(ms.contains("visitClassAnnotation"), "declares visitClassAnnotation");
        check(ms.contains("visitClassAttribute"), "declares visitClassAttribute");
        check(ms.contains("visitClassEnd"), "declares visitClassEnd");
        check(ms.contains("visitCode"), "declares visitCode");
        check(ms.contains("visitEnum"), "declares visitEnum");
        check(ms.contains("visitField"), "declares visitField");
        check(ms.contains("visitFieldAnnotation"), "declares visitFieldAnnotation");
        check(ms.contains("visitFieldAttribute"), "declares visitFieldAttribute");
        check(ms.contains("visitFieldEnd"), "declares visitFieldEnd");
        check(ms.contains("visitFieldInsn"), "declares visitFieldInsn");
        check(ms.contains("visitFrame"), "declares visitFrame");
        check(ms.contains("visitIincInsn"), "declares visitIincInsn");
        check(ms.contains("visitInnerClass"), "declares visitInnerClass");
        check(ms.contains("visitInsn"), "declares visitInsn");
        check(ms.contains("visitIntInsn"), "declares visitIntInsn");
        check(ms.contains("visitInvokeDynamicInsn"), "declares visitInvokeDynamicInsn");
        check(ms.contains("visitJumpInsn"), "declares visitJumpInsn");
        check(ms.contains("visitLabel"), "declares visitLabel");
        check(ms.contains("visitLdcInsn"), "declares visitLdcInsn");
        check(ms.contains("visitLineNumber"), "declares visitLineNumber");
        check(ms.contains("visitLocalVariable"), "declares visitLocalVariable");
        check(ms.contains("visitLookupSwitchInsn"), "declares visitLookupSwitchInsn");
        check(ms.contains("visitMaxs"), "declares visitMaxs");
        check(ms.contains("visitMethod"), "declares visitMethod");
        check(ms.contains("visitMethodAnnotation"), "declares visitMethodAnnotation");
        check(ms.contains("visitMethodAttribute"), "declares visitMethodAttribute");
        check(ms.contains("visitMethodEnd"), "declares visitMethodEnd");
        check(ms.contains("visitMethodInsn"), "declares visitMethodInsn");
        check(ms.contains("visitMultiANewArrayInsn"), "declares visitMultiANewArrayInsn");
        check(ms.contains("visitOuterClass"), "declares visitOuterClass");
        check(ms.contains("visitParameter"), "declares visitParameter");
        check(ms.contains("visitParameterAnnotation"), "declares visitParameterAnnotation");
        check(ms.contains("visitSource"), "declares visitSource");
        check(ms.contains("visitTableSwitchInsn"), "declares visitTableSwitchInsn");
        check(ms.contains("visitTryCatchBlock"), "declares visitTryCatchBlock");
        check(ms.contains("visitTypeInsn"), "declares visitTypeInsn");
        check(ms.contains("visitVarInsn"), "declares visitVarInsn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_SIGNATURE"), "declares field CLASS_SIGNATURE");
        check(fs.contains("FIELD_DESCRIPTOR"), "declares field FIELD_DESCRIPTOR");
        check(fs.contains("FIELD_SIGNATURE"), "declares field FIELD_SIGNATURE");
        check(fs.contains("INTERNAL_NAME"), "declares field INTERNAL_NAME");
        check(fs.contains("METHOD_DESCRIPTOR"), "declares field METHOD_DESCRIPTOR");
        check(fs.contains("METHOD_SIGNATURE"), "declares field METHOD_SIGNATURE");
        check(fs.contains("cr"), "declares field cr");
        check(fs.contains("currentBlock"), "declares field currentBlock");
        check(fs.contains("currentClassName"), "declares field currentClassName");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("graph"), "declares field graph");
        check(fs.contains("labelIter"), "declares field labelIter");
        check(fs.contains("labelNames"), "declares field labelNames");
        check(fs.contains("lastWasEllipse"), "declares field lastWasEllipse");
        check(fs.contains("lastWasNop"), "declares field lastWasNop");
        check(fs.contains("localVarsStarted"), "declares field localVarsStarted");
        check(fs.contains("tab"), "declares field tab");
        check(fs.contains("tab2"), "declares field tab2");
        check(fs.contains("tab3"), "declares field tab3");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptEnvironment", "jdk.nashorn.internal.ir.debug.NashornClassReader"), "declares ctor(jdk.nashorn.internal.runtime.ScriptEnvironment,jdk.nashorn.internal.ir.debug.NashornClassReader)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptEnvironment", "jdk.nashorn.internal.ir.debug.NashornClassReader", "java.util.Iterator", "jdk.nashorn.internal.ir.debug.NashornTextifier$Graph"), "declares ctor(jdk.nashorn.internal.runtime.ScriptEnvironment,jdk.nashorn.internal.ir.debug.NashornClassReader,java.util.Iterator,jdk.nashorn.internal.ir.debug.NashornTextifier$Graph)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
