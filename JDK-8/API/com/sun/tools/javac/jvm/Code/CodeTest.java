/*
 * @test
 * @summary com.sun.tools.javac.jvm.Code conformance: hierarchy and declared members via reflection.
 * @run main CodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CodeTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.Code");
        check(c.getName().equals("com.sun.tools.javac.jvm.Code"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addCatch"), "declares addCatch");
        check(ms.contains("addLineNumber"), "declares addLineNumber");
        check(ms.contains("addLocalVar"), "declares addLocalVar");
        check(ms.contains("adjustAliveRanges"), "declares adjustAliveRanges");
        check(ms.contains("align"), "declares align");
        check(ms.contains("arraycode"), "declares arraycode");
        check(ms.contains("branch"), "declares branch");
        check(ms.contains("checkLimits"), "declares checkLimits");
        check(ms.contains("compressCatchTable"), "declares compressCatchTable");
        check(ms.contains("curCP"), "declares curCP");
        check(ms.contains("emit1"), "declares emit1");
        check(ms.contains("emit2"), "declares emit2");
        check(ms.contains("emit4"), "declares emit4");
        check(ms.contains("emitAnewarray"), "declares emitAnewarray");
        check(ms.contains("emitCLDCStackMap"), "declares emitCLDCStackMap");
        check(ms.contains("emitInvokedynamic"), "declares emitInvokedynamic");
        check(ms.contains("emitInvokeinterface"), "declares emitInvokeinterface");
        check(ms.contains("emitInvokespecial"), "declares emitInvokespecial");
        check(ms.contains("emitInvokestatic"), "declares emitInvokestatic");
        check(ms.contains("emitInvokevirtual"), "declares emitInvokevirtual");
        check(ms.contains("emitJump"), "declares emitJump");
        check(ms.contains("emitLdc"), "declares emitLdc");
        check(ms.contains("emitMultianewarray"), "declares emitMultianewarray");
        check(ms.contains("emitNewarray"), "declares emitNewarray");
        check(ms.contains("emitStackMap"), "declares emitStackMap");
        check(ms.contains("emitStackMapFrame"), "declares emitStackMapFrame");
        check(ms.contains("emitop"), "declares emitop");
        check(ms.contains("emitop0"), "declares emitop0");
        check(ms.contains("emitop1"), "declares emitop1");
        check(ms.contains("emitop1w"), "declares emitop1w");
        check(ms.contains("emitop2"), "declares emitop2");
        check(ms.contains("emitop4"), "declares emitop4");
        check(ms.contains("endScope"), "declares endScope");
        check(ms.contains("endScopes"), "declares endScopes");
        check(ms.contains("entryPoint"), "declares entryPoint");
        check(ms.contains("fillExceptionParameterPositions"), "declares fillExceptionParameterPositions");
        check(ms.contains("fillLocalVarPosition"), "declares fillLocalVarPosition");
        check(ms.contains("findExceptionIndex"), "declares findExceptionIndex");
        check(ms.contains("get1"), "declares get1");
        check(ms.contains("get2"), "declares get2");
        check(ms.contains("get4"), "declares get4");
        check(ms.contains("getInitialFrame"), "declares getInitialFrame");
        check(ms.contains("getLVTSize"), "declares getLVTSize");
        check(ms.contains("getLocalsSize"), "declares getLocalsSize");
        check(ms.contains("isAlive"), "declares isAlive");
        check(ms.contains("markDead"), "declares markDead");
        check(ms.contains("markStatBegin"), "declares markStatBegin");
        check(ms.contains("mergeChains"), "declares mergeChains");
        check(ms.contains("mnem"), "declares mnem");
        check(ms.contains("negate"), "declares negate");
        check(ms.contains("newLocal"), "declares newLocal");
        check(ms.contains("newRegSegment"), "declares newRegSegment");
        check(ms.contains("postop"), "declares postop");
        check(ms.contains("put1"), "declares put1");
        check(ms.contains("put2"), "declares put2");
        check(ms.contains("put4"), "declares put4");
        check(ms.contains("putVar"), "declares putVar");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("resolvePending"), "declares resolvePending");
        check(ms.contains("setDefined"), "declares setDefined");
        check(ms.contains("setUndefined"), "declares setUndefined");
        check(ms.contains("statBegin"), "declares statBegin");
        check(ms.contains("truncate"), "declares truncate");
        check(ms.contains("typeForPool"), "declares typeForPool");
        check(ms.contains("typecode"), "declares typecode");
        check(ms.contains("width"), "declares width");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("alive"), "declares field alive");
        check(fs.contains("catchInfo"), "declares field catchInfo");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("cp"), "declares field cp");
        check(fs.contains("crt"), "declares field crt");
        check(fs.contains("debugCode"), "declares field debugCode");
        check(fs.contains("fatcode"), "declares field fatcode");
        check(fs.contains("fixedPc"), "declares field fixedPc");
        check(fs.contains("frameBeforeLast"), "declares field frameBeforeLast");
        check(fs.contains("jsrReturnValue"), "declares field jsrReturnValue");
        check(fs.contains("lastFrame"), "declares field lastFrame");
        check(fs.contains("lastStackMapPC"), "declares field lastStackMapPC");
        check(fs.contains("lineDebugInfo"), "declares field lineDebugInfo");
        check(fs.contains("lineInfo"), "declares field lineInfo");
        check(fs.contains("lineMap"), "declares field lineMap");
        check(fs.contains("lvar"), "declares field lvar");
        check(fs.contains("max_locals"), "declares field max_locals");
        check(fs.contains("max_stack"), "declares field max_stack");
        check(fs.contains("meth"), "declares field meth");
        check(fs.contains("needStackMap"), "declares field needStackMap");
        check(fs.contains("nextreg"), "declares field nextreg");
        check(fs.contains("pendingJumps"), "declares field pendingJumps");
        check(fs.contains("pendingStackMap"), "declares field pendingStackMap");
        check(fs.contains("pendingStatPos"), "declares field pendingStatPos");
        check(fs.contains("pool"), "declares field pool");
        check(fs.contains("stackMap"), "declares field stackMap");
        check(fs.contains("stackMapBuffer"), "declares field stackMapBuffer");
        check(fs.contains("stackMapBufferSize"), "declares field stackMapBufferSize");
        check(fs.contains("stackMapTableBuffer"), "declares field stackMapTableBuffer");
        check(fs.contains("state"), "declares field state");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("varBuffer"), "declares field varBuffer");
        check(fs.contains("varBufferSize"), "declares field varBufferSize");
        check(fs.contains("varDebugInfo"), "declares field varDebugInfo");
        check(hasCtor(c, "com.sun.tools.javac.code.Symbol$MethodSymbol", "boolean", "com.sun.tools.javac.util.Position$LineMap", "boolean", "com.sun.tools.javac.jvm.Code$StackMapFormat", "boolean", "com.sun.tools.javac.jvm.CRTable", "com.sun.tools.javac.code.Symtab", "com.sun.tools.javac.code.Types", "com.sun.tools.javac.jvm.Pool"), "declares ctor(com.sun.tools.javac.code.Symbol$MethodSymbol,boolean,com.sun.tools.javac.util.Position$LineMap,boolean,com.sun.tools.javac.jvm.Code$StackMapFormat,boolean,com.sun.tools.javac.jvm.CRTable,com.sun.tools.javac.code.Symtab,com.sun.tools.javac.code.Types,com.sun.tools.javac.jvm.Pool)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
