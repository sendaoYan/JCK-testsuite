/*
 * @test
 * @summary sun.jvm.hotspot.jdi.VirtualMachineImpl conformance: hierarchy and declared members via reflection.
 * @run main VirtualMachineImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VirtualMachineImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.VirtualMachineImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.VirtualMachineImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.MirrorImpl"), "superclass sun.jvm.hotspot.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.PathSearchingVirtualMachine"), "implements com.sun.jdi.PathSearchingVirtualMachine");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addReferenceType"), "declares addReferenceType");
        check(ms.contains("allClasses"), "declares allClasses");
        check(ms.contains("allObjects"), "declares allObjects");
        check(ms.contains("allThreads"), "declares allThreads");
        check(ms.contains("arrayMirror"), "declares arrayMirror");
        check(ms.contains("baseDirectory"), "declares baseDirectory");
        check(ms.contains("bootClassPath"), "declares bootClassPath");
        check(ms.contains("bootstrapClasses"), "declares bootstrapClasses");
        check(ms.contains("canAddMethod"), "declares canAddMethod");
        check(ms.contains("canBeModified"), "declares canBeModified");
        check(ms.contains("canForceEarlyReturn"), "declares canForceEarlyReturn");
        check(ms.contains("canGet1_5LanguageFeatures"), "declares canGet1_5LanguageFeatures");
        check(ms.contains("canGetBytecodes"), "declares canGetBytecodes");
        check(ms.contains("canGetClassFileVersion"), "declares canGetClassFileVersion");
        check(ms.contains("canGetConstantPool"), "declares canGetConstantPool");
        check(ms.contains("canGetCurrentContendedMonitor"), "declares canGetCurrentContendedMonitor");
        check(ms.contains("canGetInstanceInfo"), "declares canGetInstanceInfo");
        check(ms.contains("canGetMethodReturnValues"), "declares canGetMethodReturnValues");
        check(ms.contains("canGetMonitorFrameInfo"), "declares canGetMonitorFrameInfo");
        check(ms.contains("canGetMonitorInfo"), "declares canGetMonitorInfo");
        check(ms.contains("canGetOwnedMonitorInfo"), "declares canGetOwnedMonitorInfo");
        check(ms.contains("canGetSourceDebugExtension"), "declares canGetSourceDebugExtension");
        check(ms.contains("canGetSyntheticAttribute"), "declares canGetSyntheticAttribute");
        check(ms.contains("canPopFrames"), "declares canPopFrames");
        check(ms.contains("canRedefineClasses"), "declares canRedefineClasses");
        check(ms.contains("canRequestMonitorEvents"), "declares canRequestMonitorEvents");
        check(ms.contains("canRequestVMDeathEvent"), "declares canRequestVMDeathEvent");
        check(ms.contains("canUnrestrictedlyRedefineClasses"), "declares canUnrestrictedlyRedefineClasses");
        check(ms.contains("canUseInstanceFilters"), "declares canUseInstanceFilters");
        check(ms.contains("canUseSourceNameFilters"), "declares canUseSourceNameFilters");
        check(ms.contains("canWalkHeap"), "declares canWalkHeap");
        check(ms.contains("canWatchFieldAccess"), "declares canWatchFieldAccess");
        check(ms.contains("canWatchFieldModification"), "declares canWatchFieldModification");
        check(ms.contains("classLoaderMirror"), "declares classLoaderMirror");
        check(ms.contains("classObjectMirror"), "declares classObjectMirror");
        check(ms.contains("classPath"), "declares classPath");
        check(ms.contains("classesByName"), "declares classesByName");
        check(ms.contains("createVirtualMachineForCorefile"), "declares createVirtualMachineForCorefile");
        check(ms.contains("createVirtualMachineForPID"), "declares createVirtualMachineForPID");
        check(ms.contains("createVirtualMachineForServer"), "declares createVirtualMachineForServer");
        check(ms.contains("description"), "declares description");
        check(ms.contains("dispose"), "declares dispose");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("eventQueue"), "declares eventQueue");
        check(ms.contains("eventRequestManager"), "declares eventRequestManager");
        check(ms.contains("exit"), "declares exit");
        check(ms.contains("findBootType"), "declares findBootType");
        check(ms.contains("findReferenceTypes"), "declares findReferenceTypes");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getAllThreads"), "declares getAllThreads");
        check(ms.contains("getDefaultStratum"), "declares getDefaultStratum");
        check(ms.contains("getPath"), "declares getPath");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("init"), "declares init");
        check(ms.contains("initClassNameSymbols"), "declares initClassNameSymbols");
        check(ms.contains("initReferenceTypes"), "declares initReferenceTypes");
        check(ms.contains("instanceCounts"), "declares instanceCounts");
        check(ms.contains("javaIoSerializable"), "declares javaIoSerializable");
        check(ms.contains("javaLangCloneable"), "declares javaLangCloneable");
        check(ms.contains("javaLangEnum"), "declares javaLangEnum");
        check(ms.contains("javaLangObject"), "declares javaLangObject");
        check(ms.contains("javaLangThrowable"), "declares javaLangThrowable");
        check(ms.contains("mirrorOf"), "declares mirrorOf");
        check(ms.contains("mirrorOfVoid"), "declares mirrorOfVoid");
        check(ms.contains("name"), "declares name");
        check(ms.contains("notifyDispose"), "declares notifyDispose");
        check(ms.contains("objectMirror"), "declares objectMirror");
        check(ms.contains("objectsByExactType"), "declares objectsByExactType");
        check(ms.contains("objectsBySubType"), "declares objectsBySubType");
        check(ms.contains("objectsByType"), "declares objectsByType");
        check(ms.contains("primitiveTypeMirror"), "declares primitiveTypeMirror");
        check(ms.contains("process"), "declares process");
        check(ms.contains("processQueue"), "declares processQueue");
        check(ms.contains("redefineClasses"), "declares redefineClasses");
        check(ms.contains("referenceType"), "declares referenceType");
        check(ms.contains("removeObjectMirror"), "declares removeObjectMirror");
        check(ms.contains("resume"), "declares resume");
        check(ms.contains("retrieveAllClasses"), "declares retrieveAllClasses");
        check(ms.contains("saObjectHeap"), "declares saObjectHeap");
        check(ms.contains("saSymbolTable"), "declares saSymbolTable");
        check(ms.contains("saSystemDictionary"), "declares saSystemDictionary");
        check(ms.contains("saUniverse"), "declares saUniverse");
        check(ms.contains("saVM"), "declares saVM");
        check(ms.contains("setDebugTraceMode"), "declares setDebugTraceMode");
        check(ms.contains("setDefaultStratum"), "declares setDefaultStratum");
        check(ms.contains("setDisposeObserver"), "declares setDisposeObserver");
        check(ms.contains("stringMirror"), "declares stringMirror");
        check(ms.contains("suspend"), "declares suspend");
        check(ms.contains("theBooleanType"), "declares theBooleanType");
        check(ms.contains("theByteType"), "declares theByteType");
        check(ms.contains("theCharType"), "declares theCharType");
        check(ms.contains("theDoubleType"), "declares theDoubleType");
        check(ms.contains("theFloatType"), "declares theFloatType");
        check(ms.contains("theIntegerType"), "declares theIntegerType");
        check(ms.contains("theLongType"), "declares theLongType");
        check(ms.contains("theShortType"), "declares theShortType");
        check(ms.contains("theVoidType"), "declares theVoidType");
        check(ms.contains("threadGroupForJDI"), "declares threadGroupForJDI");
        check(ms.contains("threadGroupMirror"), "declares threadGroupMirror");
        check(ms.contains("threadMirror"), "declares threadMirror");
        check(ms.contains("throwNotReadOnlyException"), "declares throwNotReadOnlyException");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("topLevelThreadGroups"), "declares topLevelThreadGroups");
        check(ms.contains("version"), "declares version");
        check(ms.contains("virtualMachine"), "declares virtualMachine");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allThreads"), "declares field allThreads");
        check(fs.contains("bootstrapClasses"), "declares field bootstrapClasses");
        check(fs.contains("defaultStratum"), "declares field defaultStratum");
        check(fs.contains("disposeObserver"), "declares field disposeObserver");
        check(fs.contains("javaIoSerializable"), "declares field javaIoSerializable");
        check(fs.contains("javaLangClass"), "declares field javaLangClass");
        check(fs.contains("javaLangClassLoader"), "declares field javaLangClassLoader");
        check(fs.contains("javaLangCloneable"), "declares field javaLangCloneable");
        check(fs.contains("javaLangEnum"), "declares field javaLangEnum");
        check(fs.contains("javaLangObject"), "declares field javaLangObject");
        check(fs.contains("javaLangString"), "declares field javaLangString");
        check(fs.contains("javaLangThread"), "declares field javaLangThread");
        check(fs.contains("javaLangThreadGroup"), "declares field javaLangThreadGroup");
        check(fs.contains("javaLangThrowable"), "declares field javaLangThrowable");
        check(fs.contains("objectsByID"), "declares field objectsByID");
        check(fs.contains("referenceQueue"), "declares field referenceQueue");
        check(fs.contains("retrievedAllTypes"), "declares field retrievedAllTypes");
        check(fs.contains("saAgent"), "declares field saAgent");
        check(fs.contains("saObjectHeap"), "declares field saObjectHeap");
        check(fs.contains("saSymbolTable"), "declares field saSymbolTable");
        check(fs.contains("saSystemDictionary"), "declares field saSystemDictionary");
        check(fs.contains("saUniverse"), "declares field saUniverse");
        check(fs.contains("saVM"), "declares field saVM");
        check(fs.contains("sequenceNumber"), "declares field sequenceNumber");
        check(fs.contains("theBooleanType"), "declares field theBooleanType");
        check(fs.contains("theByteType"), "declares field theByteType");
        check(fs.contains("theCharType"), "declares field theCharType");
        check(fs.contains("theDoubleType"), "declares field theDoubleType");
        check(fs.contains("theFloatType"), "declares field theFloatType");
        check(fs.contains("theIntegerType"), "declares field theIntegerType");
        check(fs.contains("theLongType"), "declares field theLongType");
        check(fs.contains("theShortType"), "declares field theShortType");
        check(fs.contains("theVoidType"), "declares field theVoidType");
        check(fs.contains("threadGroupForJDI"), "declares field threadGroupForJDI");
        check(fs.contains("topLevelGroups"), "declares field topLevelGroups");
        check(fs.contains("typesByID"), "declares field typesByID");
        check(fs.contains("typesBySignature"), "declares field typesBySignature");
        check(fs.contains("vmCannotBeModifiedExceptionClass"), "declares field vmCannotBeModifiedExceptionClass");
        check(fs.contains("vmmgr"), "declares field vmmgr");
        check(fs.contains("voidVal"), "declares field voidVal");
        check(hasCtor(c, "com.sun.jdi.VirtualMachineManager", "int"), "declares ctor(com.sun.jdi.VirtualMachineManager,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
