/*
 * @test
 * @summary sun.jvm.hotspot.runtime.VM conformance: hierarchy and declared members via reflection.
 * @run main VMTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VMTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.VM");
        check(c.getName().equals("sun.jvm.hotspot.runtime.VM"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("alignDown"), "declares alignDown");
        check(ms.contains("alignUp"), "declares alignUp");
        check(ms.contains("buildIntFromShorts"), "declares buildIntFromShorts");
        check(ms.contains("buildLongFromIntsPD"), "declares buildLongFromIntsPD");
        check(ms.contains("checkVMVersion"), "declares checkVMVersion");
        check(ms.contains("fireVMResumed"), "declares fireVMResumed");
        check(ms.contains("fireVMSuspended"), "declares fireVMSuspended");
        check(ms.contains("getAddressSize"), "declares getAddressSize");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getBytes"), "declares getBytes");
        check(ms.contains("getBytesPerLong"), "declares getBytesPerLong");
        check(ms.contains("getBytesPerWord"), "declares getBytesPerWord");
        check(ms.contains("getCPU"), "declares getCPU");
        check(ms.contains("getCodeCache"), "declares getCodeCache");
        check(ms.contains("getCommandLineFlag"), "declares getCommandLineFlag");
        check(ms.contains("getCommandLineFlags"), "declares getCommandLineFlags");
        check(ms.contains("getDebugger"), "declares getDebugger");
        check(ms.contains("getHeapOopSize"), "declares getHeapOopSize");
        check(ms.contains("getHeapWordSize"), "declares getHeapWordSize");
        check(ms.contains("getIntSize"), "declares getIntSize");
        check(ms.contains("getInterpreter"), "declares getInterpreter");
        check(ms.contains("getInvalidOSREntryBCI"), "declares getInvalidOSREntryBCI");
        check(ms.contains("getInvocationEntryBCI"), "declares getInvocationEntryBCI");
        check(ms.contains("getJNIHandles"), "declares getJNIHandles");
        check(ms.contains("getKlassPtrSize"), "declares getKlassPtrSize");
        check(ms.contains("getLogAddressSize"), "declares getLogAddressSize");
        check(ms.contains("getLogMinObjAlignmentInBytes"), "declares getLogMinObjAlignmentInBytes");
        check(ms.contains("getMinObjAlignmentInBytes"), "declares getMinObjAlignmentInBytes");
        check(ms.contains("getOS"), "declares getOS");
        check(ms.contains("getObjectAlignmentInBytes"), "declares getObjectAlignmentInBytes");
        check(ms.contains("getObjectHeap"), "declares getObjectHeap");
        check(ms.contains("getObjectSynchronizer"), "declares getObjectSynchronizer");
        check(ms.contains("getOopSize"), "declares getOopSize");
        check(ms.contains("getReserveForAllocationPrefetch"), "declares getReserveForAllocationPrefetch");
        check(ms.contains("getRevPtrs"), "declares getRevPtrs");
        check(ms.contains("getRuntime1"), "declares getRuntime1");
        check(ms.contains("getStackBias"), "declares getStackBias");
        check(ms.contains("getStringTable"), "declares getStringTable");
        check(ms.contains("getStubRoutines"), "declares getStubRoutines");
        check(ms.contains("getSymbolTable"), "declares getSymbolTable");
        check(ms.contains("getSystemDictionary"), "declares getSystemDictionary");
        check(ms.contains("getSystemProperties"), "declares getSystemProperties");
        check(ms.contains("getSystemProperty"), "declares getSystemProperty");
        check(ms.contains("getThreads"), "declares getThreads");
        check(ms.contains("getTypeDataBase"), "declares getTypeDataBase");
        check(ms.contains("getUniverse"), "declares getUniverse");
        check(ms.contains("getUseTLAB"), "declares getUseTLAB");
        check(ms.contains("getVM"), "declares getVM");
        check(ms.contains("getVMInternalInfo"), "declares getVMInternalInfo");
        check(ms.contains("getVMRegImplInfo"), "declares getVMRegImplInfo");
        check(ms.contains("getVMRelease"), "declares getVMRelease");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isBigEndian"), "declares isBigEndian");
        check(ms.contains("isClientCompiler"), "declares isClientCompiler");
        check(ms.contains("isCompressedKlassPointersEnabled"), "declares isCompressedKlassPointersEnabled");
        check(ms.contains("isCompressedOopsEnabled"), "declares isCompressedOopsEnabled");
        check(ms.contains("isCore"), "declares isCore");
        check(ms.contains("isDebugging"), "declares isDebugging");
        check(ms.contains("isJavaPCDbg"), "declares isJavaPCDbg");
        check(ms.contains("isLP64"), "declares isLP64");
        check(ms.contains("isServerCompiler"), "declares isServerCompiler");
        check(ms.contains("isSharingEnabled"), "declares isSharingEnabled");
        check(ms.contains("lookupIntConstant"), "declares lookupIntConstant");
        check(ms.contains("lookupType"), "declares lookupType");
        check(ms.contains("readCommandLineFlags"), "declares readCommandLineFlags");
        check(ms.contains("readSystemProperties"), "declares readSystemProperties");
        check(ms.contains("registerVMInitializedObserver"), "declares registerVMInitializedObserver");
        check(ms.contains("registerVMResumedObserver"), "declares registerVMResumedObserver");
        check(ms.contains("registerVMSuspendedObserver"), "declares registerVMSuspendedObserver");
        check(ms.contains("setRevPtrs"), "declares setRevPtrs");
        check(ms.contains("shutdown"), "declares shutdown");
        check(ms.contains("useDerivedPointerTable"), "declares useDerivedPointerTable");
        check(ms.contains("wizardMode"), "declares wizardMode");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("boolType"), "declares field boolType");
        check(fs.contains("bytes"), "declares field bytes");
        check(fs.contains("bytesPerLong"), "declares field bytesPerLong");
        check(fs.contains("bytesPerWord"), "declares field bytesPerWord");
        check(fs.contains("codeCache"), "declares field codeCache");
        check(fs.contains("commandLineFlags"), "declares field commandLineFlags");
        check(fs.contains("compressedKlassPointersEnabled"), "declares field compressedKlassPointersEnabled");
        check(fs.contains("compressedOopsEnabled"), "declares field compressedOopsEnabled");
        check(fs.contains("db"), "declares field db");
        check(fs.contains("debugger"), "declares field debugger");
        check(fs.contains("dict"), "declares field dict");
        check(fs.contains("disableDerivedPointerTableCheck"), "declares field disableDerivedPointerTableCheck");
        check(fs.contains("flagsMap"), "declares field flagsMap");
        check(fs.contains("handles"), "declares field handles");
        check(fs.contains("heap"), "declares field heap");
        check(fs.contains("heapOopSize"), "declares field heapOopSize");
        check(fs.contains("heapWordSize"), "declares field heapWordSize");
        check(fs.contains("interpreter"), "declares field interpreter");
        check(fs.contains("intxType"), "declares field intxType");
        check(fs.contains("invalidOSREntryBCI"), "declares field invalidOSREntryBCI");
        check(fs.contains("invocationEntryBCI"), "declares field invocationEntryBCI");
        check(fs.contains("isBigEndian"), "declares field isBigEndian");
        check(fs.contains("isLP64"), "declares field isLP64");
        check(fs.contains("klassPtrSize"), "declares field klassPtrSize");
        check(fs.contains("logAddressSize"), "declares field logAddressSize");
        check(fs.contains("logMinObjAlignmentInBytes"), "declares field logMinObjAlignmentInBytes");
        check(fs.contains("minObjAlignmentInBytes"), "declares field minObjAlignmentInBytes");
        check(fs.contains("objectAlignmentInBytes"), "declares field objectAlignmentInBytes");
        check(fs.contains("oopSize"), "declares field oopSize");
        check(fs.contains("reserveForAllocationPrefetch"), "declares field reserveForAllocationPrefetch");
        check(fs.contains("revPtrs"), "declares field revPtrs");
        check(fs.contains("runtime1"), "declares field runtime1");
        check(fs.contains("saProps"), "declares field saProps");
        check(fs.contains("sharingEnabled"), "declares field sharingEnabled");
        check(fs.contains("soleInstance"), "declares field soleInstance");
        check(fs.contains("stackBias"), "declares field stackBias");
        check(fs.contains("strings"), "declares field strings");
        check(fs.contains("stubRoutines"), "declares field stubRoutines");
        check(fs.contains("symbols"), "declares field symbols");
        check(fs.contains("synchronizer"), "declares field synchronizer");
        check(fs.contains("sysProps"), "declares field sysProps");
        check(fs.contains("threads"), "declares field threads");
        check(fs.contains("uintxType"), "declares field uintxType");
        check(fs.contains("universe"), "declares field universe");
        check(fs.contains("usingClientCompiler"), "declares field usingClientCompiler");
        check(fs.contains("usingServerCompiler"), "declares field usingServerCompiler");
        check(fs.contains("vmInitializedObservers"), "declares field vmInitializedObservers");
        check(fs.contains("vmInternalInfo"), "declares field vmInternalInfo");
        check(fs.contains("vmRelease"), "declares field vmRelease");
        check(fs.contains("vmResumedObservers"), "declares field vmResumedObservers");
        check(fs.contains("vmSuspendedObservers"), "declares field vmSuspendedObservers");
        check(fs.contains("vmregImpl"), "declares field vmregImpl");
        check(hasCtor(c, "sun.jvm.hotspot.types.TypeDataBase", "sun.jvm.hotspot.debugger.JVMDebugger", "boolean"), "declares ctor(sun.jvm.hotspot.types.TypeDataBase,sun.jvm.hotspot.debugger.JVMDebugger,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
