/*
 * @test
 * @summary sun.jvm.hotspot.runtime.VMOps conformance: hierarchy and declared members via reflection.
 * @run main VMOpsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VMOpsTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.VMOps");
        check(c.getName().equals("sun.jvm.hotspot.runtime.VMOps"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BulkRevokeBias"), "declares field BulkRevokeBias");
        check(fs.contains("CGC_Operation"), "declares field CGC_Operation");
        check(fs.contains("CMS_Final_Remark"), "declares field CMS_Final_Remark");
        check(fs.contains("CMS_Initial_Mark"), "declares field CMS_Initial_Mark");
        check(fs.contains("ChangeBreakpoints"), "declares field ChangeBreakpoints");
        check(fs.contains("ChangeSingleStep"), "declares field ChangeSingleStep");
        check(fs.contains("CollectForMetadataAllocation"), "declares field CollectForMetadataAllocation");
        check(fs.contains("Deoptimize"), "declares field Deoptimize");
        check(fs.contains("DeoptimizeAll"), "declares field DeoptimizeAll");
        check(fs.contains("DeoptimizeFrame"), "declares field DeoptimizeFrame");
        check(fs.contains("DeoptimizeTheWorld"), "declares field DeoptimizeTheWorld");
        check(fs.contains("Dummy"), "declares field Dummy");
        check(fs.contains("EnableBiasedLocking"), "declares field EnableBiasedLocking");
        check(fs.contains("EnterInterpOnlyMode"), "declares field EnterInterpOnlyMode");
        check(fs.contains("Exit"), "declares field Exit");
        check(fs.contains("FindDeadlocks"), "declares field FindDeadlocks");
        check(fs.contains("ForceAsyncSafepoint"), "declares field ForceAsyncSafepoint");
        check(fs.contains("ForceSafepoint"), "declares field ForceSafepoint");
        check(fs.contains("G1CollectForAllocation"), "declares field G1CollectForAllocation");
        check(fs.contains("G1CollectFull"), "declares field G1CollectFull");
        check(fs.contains("G1IncCollectionPause"), "declares field G1IncCollectionPause");
        check(fs.contains("GC_HeapInspection"), "declares field GC_HeapInspection");
        check(fs.contains("GenCollectForAllocation"), "declares field GenCollectForAllocation");
        check(fs.contains("GenCollectFull"), "declares field GenCollectFull");
        check(fs.contains("GenCollectFullConcurrent"), "declares field GenCollectFullConcurrent");
        check(fs.contains("GetAllStackTraces"), "declares field GetAllStackTraces");
        check(fs.contains("GetCurrentContendedMonitor"), "declares field GetCurrentContendedMonitor");
        check(fs.contains("GetCurrentLocation"), "declares field GetCurrentLocation");
        check(fs.contains("GetFrameCount"), "declares field GetFrameCount");
        check(fs.contains("GetFrameLocation"), "declares field GetFrameLocation");
        check(fs.contains("GetMultipleStackTraces"), "declares field GetMultipleStackTraces");
        check(fs.contains("GetObjectMonitorUsage"), "declares field GetObjectMonitorUsage");
        check(fs.contains("GetOrSetLocal"), "declares field GetOrSetLocal");
        check(fs.contains("GetOwnedMonitorInfo"), "declares field GetOwnedMonitorInfo");
        check(fs.contains("GetStackTrace"), "declares field GetStackTrace");
        check(fs.contains("GetThreadListStackTraces"), "declares field GetThreadListStackTraces");
        check(fs.contains("HeapDumper"), "declares field HeapDumper");
        check(fs.contains("HeapIterateOperation"), "declares field HeapIterateOperation");
        check(fs.contains("HeapWalkOperation"), "declares field HeapWalkOperation");
        check(fs.contains("JFRCheckpoint"), "declares field JFRCheckpoint");
        check(fs.contains("JNIFunctionTableCopier"), "declares field JNIFunctionTableCopier");
        check(fs.contains("LinuxDllLoad"), "declares field LinuxDllLoad");
        check(fs.contains("ParallelGCFailedAllocation"), "declares field ParallelGCFailedAllocation");
        check(fs.contains("ParallelGCSystemGC"), "declares field ParallelGCSystemGC");
        check(fs.contains("PopulateDumpSharedSpace"), "declares field PopulateDumpSharedSpace");
        check(fs.contains("PrintJNI"), "declares field PrintJNI");
        check(fs.contains("PrintThreads"), "declares field PrintThreads");
        check(fs.contains("RedefineClasses"), "declares field RedefineClasses");
        check(fs.contains("ReportJavaOutOfMemory"), "declares field ReportJavaOutOfMemory");
        check(fs.contains("RevokeBias"), "declares field RevokeBias");
        check(fs.contains("Terminating"), "declares field Terminating");
        check(fs.contains("ThreadDump"), "declares field ThreadDump");
        check(fs.contains("ThreadStop"), "declares field ThreadStop");
        check(fs.contains("UnlinkSymbols"), "declares field UnlinkSymbols");
        check(fs.contains("Verify"), "declares field Verify");
        check(fs.contains("ZombieAll"), "declares field ZombieAll");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
