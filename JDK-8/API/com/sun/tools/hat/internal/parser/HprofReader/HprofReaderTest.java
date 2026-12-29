/*
 * @test
 * @summary com.sun.tools.hat.internal.parser.HprofReader conformance: hierarchy and declared members via reflection.
 * @run main HprofReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HprofReaderTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.parser.HprofReader");
        check(c.getName().equals("com.sun.tools.hat.internal.parser.HprofReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.hat.internal.parser.Reader"), "superclass com.sun.tools.hat.internal.parser.Reader");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.hat.internal.model.ArrayTypeCodes"), "implements com.sun.tools.hat.internal.model.ArrayTypeCodes");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getNameFromID"), "declares getNameFromID");
        check(ms.contains("getStackTraceFromSerial"), "declares getStackTraceFromSerial");
        check(ms.contains("getThreadObjectFromSequence"), "declares getThreadObjectFromSequence");
        check(ms.contains("handleEOF"), "declares handleEOF");
        check(ms.contains("read"), "declares read");
        check(ms.contains("readArray"), "declares readArray");
        check(ms.contains("readClass"), "declares readClass");
        check(ms.contains("readHeapDump"), "declares readHeapDump");
        check(ms.contains("readID"), "declares readID");
        check(ms.contains("readInstance"), "declares readInstance");
        check(ms.contains("readValue"), "declares readValue");
        check(ms.contains("readValueForType"), "declares readValueForType");
        check(ms.contains("readValueForTypeSignature"), "declares readValueForTypeSignature");
        check(ms.contains("readVersionHeader"), "declares readVersionHeader");
        check(ms.contains("signatureFromTypeId"), "declares signatureFromTypeId");
        check(ms.contains("skipBytes"), "declares skipBytes");
        check(ms.contains("toHex"), "declares toHex");
        check(ms.contains("warn"), "declares warn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HPROF_ALLOC_SITES"), "declares field HPROF_ALLOC_SITES");
        check(fs.contains("HPROF_CONTROL_SETTINGS"), "declares field HPROF_CONTROL_SETTINGS");
        check(fs.contains("HPROF_CPU_SAMPLES"), "declares field HPROF_CPU_SAMPLES");
        check(fs.contains("HPROF_END_THREAD"), "declares field HPROF_END_THREAD");
        check(fs.contains("HPROF_FRAME"), "declares field HPROF_FRAME");
        check(fs.contains("HPROF_GC_CLASS_DUMP"), "declares field HPROF_GC_CLASS_DUMP");
        check(fs.contains("HPROF_GC_INSTANCE_DUMP"), "declares field HPROF_GC_INSTANCE_DUMP");
        check(fs.contains("HPROF_GC_OBJ_ARRAY_DUMP"), "declares field HPROF_GC_OBJ_ARRAY_DUMP");
        check(fs.contains("HPROF_GC_PRIM_ARRAY_DUMP"), "declares field HPROF_GC_PRIM_ARRAY_DUMP");
        check(fs.contains("HPROF_GC_ROOT_JAVA_FRAME"), "declares field HPROF_GC_ROOT_JAVA_FRAME");
        check(fs.contains("HPROF_GC_ROOT_JNI_GLOBAL"), "declares field HPROF_GC_ROOT_JNI_GLOBAL");
        check(fs.contains("HPROF_GC_ROOT_JNI_LOCAL"), "declares field HPROF_GC_ROOT_JNI_LOCAL");
        check(fs.contains("HPROF_GC_ROOT_MONITOR_USED"), "declares field HPROF_GC_ROOT_MONITOR_USED");
        check(fs.contains("HPROF_GC_ROOT_NATIVE_STACK"), "declares field HPROF_GC_ROOT_NATIVE_STACK");
        check(fs.contains("HPROF_GC_ROOT_STICKY_CLASS"), "declares field HPROF_GC_ROOT_STICKY_CLASS");
        check(fs.contains("HPROF_GC_ROOT_THREAD_BLOCK"), "declares field HPROF_GC_ROOT_THREAD_BLOCK");
        check(fs.contains("HPROF_GC_ROOT_THREAD_OBJ"), "declares field HPROF_GC_ROOT_THREAD_OBJ");
        check(fs.contains("HPROF_GC_ROOT_UNKNOWN"), "declares field HPROF_GC_ROOT_UNKNOWN");
        check(fs.contains("HPROF_HEAP_DUMP"), "declares field HPROF_HEAP_DUMP");
        check(fs.contains("HPROF_HEAP_DUMP_END"), "declares field HPROF_HEAP_DUMP_END");
        check(fs.contains("HPROF_HEAP_DUMP_SEGMENT"), "declares field HPROF_HEAP_DUMP_SEGMENT");
        check(fs.contains("HPROF_HEAP_SUMMARY"), "declares field HPROF_HEAP_SUMMARY");
        check(fs.contains("HPROF_LOAD_CLASS"), "declares field HPROF_LOAD_CLASS");
        check(fs.contains("HPROF_LOCKSTATS_HOLD_TIME"), "declares field HPROF_LOCKSTATS_HOLD_TIME");
        check(fs.contains("HPROF_LOCKSTATS_WAIT_TIME"), "declares field HPROF_LOCKSTATS_WAIT_TIME");
        check(fs.contains("HPROF_START_THREAD"), "declares field HPROF_START_THREAD");
        check(fs.contains("HPROF_TRACE"), "declares field HPROF_TRACE");
        check(fs.contains("HPROF_UNLOAD_CLASS"), "declares field HPROF_UNLOAD_CLASS");
        check(fs.contains("HPROF_UTF8"), "declares field HPROF_UTF8");
        check(fs.contains("MAGIC_NUMBER"), "declares field MAGIC_NUMBER");
        check(fs.contains("T_CLASS"), "declares field T_CLASS");
        check(fs.contains("VERSIONS"), "declares field VERSIONS");
        check(fs.contains("VERSION_JDK12BETA3"), "declares field VERSION_JDK12BETA3");
        check(fs.contains("VERSION_JDK12BETA4"), "declares field VERSION_JDK12BETA4");
        check(fs.contains("VERSION_JDK6"), "declares field VERSION_JDK6");
        check(fs.contains("callStack"), "declares field callStack");
        check(fs.contains("classNameFromObjectID"), "declares field classNameFromObjectID");
        check(fs.contains("classNameFromSerialNo"), "declares field classNameFromSerialNo");
        check(fs.contains("currPos"), "declares field currPos");
        check(fs.contains("debugLevel"), "declares field debugLevel");
        check(fs.contains("dumpsToSkip"), "declares field dumpsToSkip");
        check(fs.contains("identifierSize"), "declares field identifierSize");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("snapshot"), "declares field snapshot");
        check(fs.contains("stackFrames"), "declares field stackFrames");
        check(fs.contains("stackTraces"), "declares field stackTraces");
        check(fs.contains("threadObjects"), "declares field threadObjects");
        check(fs.contains("version"), "declares field version");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.hat.internal.parser.PositionDataInputStream", "int", "boolean", "int"), "declares ctor(java.lang.String,com.sun.tools.hat.internal.parser.PositionDataInputStream,int,boolean,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
