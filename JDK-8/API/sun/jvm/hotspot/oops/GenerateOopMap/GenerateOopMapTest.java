/*
 * @test
 * @summary sun.jvm.hotspot.oops.GenerateOopMap conformance: hierarchy and declared members via reflection.
 * @run main GenerateOopMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenerateOopMapTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.GenerateOopMap");
        check(c.getName().equals("sun.jvm.hotspot.oops.GenerateOopMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addToRefInitSet"), "declares addToRefInitSet");
        check(ms.contains("allowRewrites"), "declares allowRewrites");
        check(ms.contains("bbCount"), "declares bbCount");
        check(ms.contains("bbIndex"), "declares bbIndex");
        check(ms.contains("checkType"), "declares checkType");
        check(ms.contains("clear_bbmark_bit"), "declares clear_bbmark_bit");
        check(ms.contains("computeMap"), "declares computeMap");
        check(ms.contains("copyCTS"), "declares copyCTS");
        check(ms.contains("copyState"), "declares copyState");
        check(ms.contains("doAstore"), "declares doAstore");
        check(ms.contains("doCheckcast"), "declares doCheckcast");
        check(ms.contains("doExceptionEdge"), "declares doExceptionEdge");
        check(ms.contains("doField"), "declares doField");
        check(ms.contains("doInterpretation"), "declares doInterpretation");
        check(ms.contains("doJsr"), "declares doJsr");
        check(ms.contains("doLdc"), "declares doLdc");
        check(ms.contains("doMethod"), "declares doMethod");
        check(ms.contains("doMonitorenter"), "declares doMonitorenter");
        check(ms.contains("doMonitorexit"), "declares doMonitorexit");
        check(ms.contains("doMultianewarray"), "declares doMultianewarray");
        check(ms.contains("doReturnMonitorCheck"), "declares doReturnMonitorCheck");
        check(ms.contains("fillInitVars"), "declares fillInitVars");
        check(ms.contains("fillStackmapEpilog"), "declares fillStackmapEpilog");
        check(ms.contains("fillStackmapForOpcodes"), "declares fillStackmapForOpcodes");
        check(ms.contains("fillStackmapProlog"), "declares fillStackmapProlog");
        check(ms.contains("gcPoints"), "declares gcPoints");
        check(ms.contains("getBasicBlockAt"), "declares getBasicBlockAt");
        check(ms.contains("getBasicBlockContaining"), "declares getBasicBlockContaining");
        check(ms.contains("getMonitorMatch"), "declares getMonitorMatch");
        check(ms.contains("getVar"), "declares getVar");
        check(ms.contains("initBasicBlocks"), "declares initBasicBlocks");
        check(ms.contains("initState"), "declares initState");
        check(ms.contains("initializeBB"), "declares initializeBB");
        check(ms.contains("initializeVars"), "declares initializeVars");
        check(ms.contains("interp1"), "declares interp1");
        check(ms.contains("interpAll"), "declares interpAll");
        check(ms.contains("interpBB"), "declares interpBB");
        check(ms.contains("isBBHeader"), "declares isBBHeader");
        check(ms.contains("jumpTargetsDo"), "declares jumpTargetsDo");
        check(ms.contains("makeContextUninitialized"), "declares makeContextUninitialized");
        check(ms.contains("markBB"), "declares markBB");
        check(ms.contains("markBBHeadersAndCountGCPoints"), "declares markBBHeadersAndCountGCPoints");
        check(ms.contains("markReachableCode"), "declares markReachableCode");
        check(ms.contains("maxLocals"), "declares maxLocals");
        check(ms.contains("mergeState"), "declares mergeState");
        check(ms.contains("mergeStateIntoBB"), "declares mergeStateIntoBB");
        check(ms.contains("mergeStateVectors"), "declares mergeStateVectors");
        check(ms.contains("method"), "declares method");
        check(ms.contains("methodsigToEffect"), "declares methodsigToEffect");
        check(ms.contains("monitorPop"), "declares monitorPop");
        check(ms.contains("monitorPush"), "declares monitorPush");
        check(ms.contains("monitorSafe"), "declares monitorSafe");
        check(ms.contains("monitors"), "declares monitors");
        check(ms.contains("nextBBStartPC"), "declares nextBBStartPC");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("possibleGCPoint"), "declares possibleGCPoint");
        check(ms.contains("pp"), "declares pp");
        check(ms.contains("ppNewRef"), "declares ppNewRef");
        check(ms.contains("ppdupswap"), "declares ppdupswap");
        check(ms.contains("ppload"), "declares ppload");
        check(ms.contains("ppop"), "declares ppop");
        check(ms.contains("ppop1"), "declares ppop1");
        check(ms.contains("ppopAny"), "declares ppopAny");
        check(ms.contains("ppstore"), "declares ppstore");
        check(ms.contains("ppush"), "declares ppush");
        check(ms.contains("ppush1"), "declares ppush1");
        check(ms.contains("printCurrentState"), "declares printCurrentState");
        check(ms.contains("printStates"), "declares printStates");
        check(ms.contains("push"), "declares push");
        check(ms.contains("reachableBasicblock"), "declares reachableBasicblock");
        check(ms.contains("recordRefvalConflict"), "declares recordRefvalConflict");
        check(ms.contains("replaceAllCTSMatches"), "declares replaceAllCTSMatches");
        check(ms.contains("reportInitVars"), "declares reportInitVars");
        check(ms.contains("reportMonitorMismatch"), "declares reportMonitorMismatch");
        check(ms.contains("reportResult"), "declares reportResult");
        check(ms.contains("reportResults"), "declares reportResults");
        check(ms.contains("restoreState"), "declares restoreState");
        check(ms.contains("resultForBasicblock"), "declares resultForBasicblock");
        check(ms.contains("retJumpTargetsDo"), "declares retJumpTargetsDo");
        check(ms.contains("rewriteRefvalConflicts"), "declares rewriteRefvalConflicts");
        check(ms.contains("setBBMarkBit"), "declares setBBMarkBit");
        check(ms.contains("setVar"), "declares setVar");
        check(ms.contains("setupMethodEntryState"), "declares setupMethodEntryState");
        check(ms.contains("sigcharToEffect"), "declares sigcharToEffect");
        check(ms.contains("stack"), "declares stack");
        check(ms.contains("stateVecToString"), "declares stateVecToString");
        check(ms.contains("updateBasicBlocks"), "declares updateBasicBlocks");
        check(ms.contains("vars"), "declares vars");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("MAXARGSIZE"), "declares field MAXARGSIZE");
        check(fs.contains("MAX_LOCAL_VARS"), "declares field MAX_LOCAL_VARS");
        check(fs.contains("TraceMonitorMismatch"), "declares field TraceMonitorMismatch");
        check(fs.contains("TraceOopMapRewrites"), "declares field TraceOopMapRewrites");
        check(fs.contains("_basic_blocks"), "declares field _basic_blocks");
        check(fs.contains("_bb_count"), "declares field _bb_count");
        check(fs.contains("_bb_hdr_bits"), "declares field _bb_hdr_bits");
        check(fs.contains("_conflict"), "declares field _conflict");
        check(fs.contains("_error_msg"), "declares field _error_msg");
        check(fs.contains("_gc_points"), "declares field _gc_points");
        check(fs.contains("_got_error"), "declares field _got_error");
        check(fs.contains("_has_exceptions"), "declares field _has_exceptions");
        check(fs.contains("_init_vars"), "declares field _init_vars");
        check(fs.contains("_itr_send"), "declares field _itr_send");
        check(fs.contains("_matching_enter_bci"), "declares field _matching_enter_bci");
        check(fs.contains("_max_locals"), "declares field _max_locals");
        check(fs.contains("_max_monitors"), "declares field _max_monitors");
        check(fs.contains("_max_stack"), "declares field _max_stack");
        check(fs.contains("_method"), "declares field _method");
        check(fs.contains("_monitor_safe"), "declares field _monitor_safe");
        check(fs.contains("_monitor_top"), "declares field _monitor_top");
        check(fs.contains("_new_var_map"), "declares field _new_var_map");
        check(fs.contains("_nof_refval_conflicts"), "declares field _nof_refval_conflicts");
        check(fs.contains("_report_for_exit_bci"), "declares field _report_for_exit_bci");
        check(fs.contains("_report_result"), "declares field _report_result");
        check(fs.contains("_report_result_for_send"), "declares field _report_result_for_send");
        check(fs.contains("_rt"), "declares field _rt");
        check(fs.contains("_stack_top"), "declares field _stack_top");
        check(fs.contains("_state"), "declares field _state");
        check(fs.contains("_state_len"), "declares field _state_len");
        check(fs.contains("_state_vec_buf"), "declares field _state_vec_buf");
        check(fs.contains("bad_monitors"), "declares field bad_monitors");
        check(fs.contains("epsilonCTS"), "declares field epsilonCTS");
        check(fs.contains("rCTS"), "declares field rCTS");
        check(fs.contains("refCTS"), "declares field refCTS");
        check(fs.contains("rrCTS"), "declares field rrCTS");
        check(fs.contains("rvrCTS"), "declares field rvrCTS");
        check(fs.contains("vCTS"), "declares field vCTS");
        check(fs.contains("valCTS"), "declares field valCTS");
        check(fs.contains("vrCTS"), "declares field vrCTS");
        check(fs.contains("vvCTS"), "declares field vvCTS");
        check(fs.contains("vvrCTS"), "declares field vvrCTS");
        check(fs.contains("vvvCTS"), "declares field vvvCTS");
        check(fs.contains("vvvrCTS"), "declares field vvvrCTS");
        check(fs.contains("vvvvCTS"), "declares field vvvvCTS");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method"), "declares ctor(sun.jvm.hotspot.oops.Method)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
