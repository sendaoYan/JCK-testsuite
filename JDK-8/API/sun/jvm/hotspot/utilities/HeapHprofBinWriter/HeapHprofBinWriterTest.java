/*
 * @test
 * @summary sun.jvm.hotspot.utilities.HeapHprofBinWriter conformance: hierarchy and declared members via reflection.
 * @run main HeapHprofBinWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HeapHprofBinWriterTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.HeapHprofBinWriter");
        check(c.getName().equals("sun.jvm.hotspot.utilities.HeapHprofBinWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.AbstractHeapGraphWriter"), "superclass sun.jvm.hotspot.utilities.AbstractHeapGraphWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fillInHeapRecordLength"), "declares fillInHeapRecordLength");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getInstanceFields"), "declares getInstanceFields");
        check(ms.contains("getSizeForFields"), "declares getSizeForFields");
        check(ms.contains("signatureToHprofKind"), "declares signatureToHprofKind");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeBooleanArray"), "declares writeBooleanArray");
        check(ms.contains("writeByteArray"), "declares writeByteArray");
        check(ms.contains("writeCharArray"), "declares writeCharArray");
        check(ms.contains("writeClass"), "declares writeClass");
        check(ms.contains("writeClassDumpRecord"), "declares writeClassDumpRecord");
        check(ms.contains("writeClassDumpRecords"), "declares writeClassDumpRecords");
        check(ms.contains("writeClasses"), "declares writeClasses");
        check(ms.contains("writeDoubleArray"), "declares writeDoubleArray");
        check(ms.contains("writeDummyTrace"), "declares writeDummyTrace");
        check(ms.contains("writeField"), "declares writeField");
        check(ms.contains("writeFieldDescriptors"), "declares writeFieldDescriptors");
        check(ms.contains("writeFileHeader"), "declares writeFileHeader");
        check(ms.contains("writeFloatArray"), "declares writeFloatArray");
        check(ms.contains("writeGlobalJNIHandle"), "declares writeGlobalJNIHandle");
        check(ms.contains("writeHeader"), "declares writeHeader");
        check(ms.contains("writeHeapRecordEpilogue"), "declares writeHeapRecordEpilogue");
        check(ms.contains("writeHeapRecordPrologue"), "declares writeHeapRecordPrologue");
        check(ms.contains("writeInstance"), "declares writeInstance");
        check(ms.contains("writeIntArray"), "declares writeIntArray");
        check(ms.contains("writeJavaThread"), "declares writeJavaThread");
        check(ms.contains("writeLocalJNIHandles"), "declares writeLocalJNIHandles");
        check(ms.contains("writeLongArray"), "declares writeLongArray");
        check(ms.contains("writeObjectArray"), "declares writeObjectArray");
        check(ms.contains("writeObjectID"), "declares writeObjectID");
        check(ms.contains("writePrimitiveArray"), "declares writePrimitiveArray");
        check(ms.contains("writeShortArray"), "declares writeShortArray");
        check(ms.contains("writeSymbol"), "declares writeSymbol");
        check(ms.contains("writeSymbolID"), "declares writeSymbolID");
        check(ms.contains("writeSymbols"), "declares writeSymbols");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BOOLEAN_BASE_OFFSET"), "declares field BOOLEAN_BASE_OFFSET");
        check(fs.contains("BOOLEAN_SIZE"), "declares field BOOLEAN_SIZE");
        check(fs.contains("BYTE_BASE_OFFSET"), "declares field BYTE_BASE_OFFSET");
        check(fs.contains("BYTE_SIZE"), "declares field BYTE_SIZE");
        check(fs.contains("CHAR_BASE_OFFSET"), "declares field CHAR_BASE_OFFSET");
        check(fs.contains("CHAR_SIZE"), "declares field CHAR_SIZE");
        check(fs.contains("DOUBLE_BASE_OFFSET"), "declares field DOUBLE_BASE_OFFSET");
        check(fs.contains("DOUBLE_SIZE"), "declares field DOUBLE_SIZE");
        check(fs.contains("DUMMY_STACK_TRACE_ID"), "declares field DUMMY_STACK_TRACE_ID");
        check(fs.contains("EMPTY_FRAME_DEPTH"), "declares field EMPTY_FRAME_DEPTH");
        check(fs.contains("FLOAT_BASE_OFFSET"), "declares field FLOAT_BASE_OFFSET");
        check(fs.contains("FLOAT_SIZE"), "declares field FLOAT_SIZE");
        check(fs.contains("HPROF_ALLOC_SITES"), "declares field HPROF_ALLOC_SITES");
        check(fs.contains("HPROF_ARRAY_OBJECT"), "declares field HPROF_ARRAY_OBJECT");
        check(fs.contains("HPROF_BOOLEAN"), "declares field HPROF_BOOLEAN");
        check(fs.contains("HPROF_BYTE"), "declares field HPROF_BYTE");
        check(fs.contains("HPROF_CHAR"), "declares field HPROF_CHAR");
        check(fs.contains("HPROF_CONTROL_SETTINGS"), "declares field HPROF_CONTROL_SETTINGS");
        check(fs.contains("HPROF_CPU_SAMPLES"), "declares field HPROF_CPU_SAMPLES");
        check(fs.contains("HPROF_DOUBLE"), "declares field HPROF_DOUBLE");
        check(fs.contains("HPROF_END_THREAD"), "declares field HPROF_END_THREAD");
        check(fs.contains("HPROF_FLOAT"), "declares field HPROF_FLOAT");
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
        check(fs.contains("HPROF_HEADER_1_0_1"), "declares field HPROF_HEADER_1_0_1");
        check(fs.contains("HPROF_HEADER_1_0_2"), "declares field HPROF_HEADER_1_0_2");
        check(fs.contains("HPROF_HEAP_DUMP"), "declares field HPROF_HEAP_DUMP");
        check(fs.contains("HPROF_HEAP_DUMP_END"), "declares field HPROF_HEAP_DUMP_END");
        check(fs.contains("HPROF_HEAP_DUMP_SEGMENT"), "declares field HPROF_HEAP_DUMP_SEGMENT");
        check(fs.contains("HPROF_HEAP_SUMMARY"), "declares field HPROF_HEAP_SUMMARY");
        check(fs.contains("HPROF_INT"), "declares field HPROF_INT");
        check(fs.contains("HPROF_LOAD_CLASS"), "declares field HPROF_LOAD_CLASS");
        check(fs.contains("HPROF_LONG"), "declares field HPROF_LONG");
        check(fs.contains("HPROF_NORMAL_OBJECT"), "declares field HPROF_NORMAL_OBJECT");
        check(fs.contains("HPROF_SEGMENTED_HEAP_DUMP_SEGMENT_SIZE"), "declares field HPROF_SEGMENTED_HEAP_DUMP_SEGMENT_SIZE");
        check(fs.contains("HPROF_SEGMENTED_HEAP_DUMP_THRESHOLD"), "declares field HPROF_SEGMENTED_HEAP_DUMP_THRESHOLD");
        check(fs.contains("HPROF_SHORT"), "declares field HPROF_SHORT");
        check(fs.contains("HPROF_START_THREAD"), "declares field HPROF_START_THREAD");
        check(fs.contains("HPROF_TRACE"), "declares field HPROF_TRACE");
        check(fs.contains("HPROF_UNLOAD_CLASS"), "declares field HPROF_UNLOAD_CLASS");
        check(fs.contains("HPROF_UTF8"), "declares field HPROF_UTF8");
        check(fs.contains("INT_BASE_OFFSET"), "declares field INT_BASE_OFFSET");
        check(fs.contains("INT_SIZE"), "declares field INT_SIZE");
        check(fs.contains("JVM_SIGNATURE_ARRAY"), "declares field JVM_SIGNATURE_ARRAY");
        check(fs.contains("JVM_SIGNATURE_BOOLEAN"), "declares field JVM_SIGNATURE_BOOLEAN");
        check(fs.contains("JVM_SIGNATURE_BYTE"), "declares field JVM_SIGNATURE_BYTE");
        check(fs.contains("JVM_SIGNATURE_CHAR"), "declares field JVM_SIGNATURE_CHAR");
        check(fs.contains("JVM_SIGNATURE_CLASS"), "declares field JVM_SIGNATURE_CLASS");
        check(fs.contains("JVM_SIGNATURE_DOUBLE"), "declares field JVM_SIGNATURE_DOUBLE");
        check(fs.contains("JVM_SIGNATURE_FLOAT"), "declares field JVM_SIGNATURE_FLOAT");
        check(fs.contains("JVM_SIGNATURE_INT"), "declares field JVM_SIGNATURE_INT");
        check(fs.contains("JVM_SIGNATURE_LONG"), "declares field JVM_SIGNATURE_LONG");
        check(fs.contains("JVM_SIGNATURE_SHORT"), "declares field JVM_SIGNATURE_SHORT");
        check(fs.contains("LONG_BASE_OFFSET"), "declares field LONG_BASE_OFFSET");
        check(fs.contains("LONG_SIZE"), "declares field LONG_SIZE");
        check(fs.contains("OBJECT_BASE_OFFSET"), "declares field OBJECT_BASE_OFFSET");
        check(fs.contains("OBJ_ID_SIZE"), "declares field OBJ_ID_SIZE");
        check(fs.contains("SHORT_BASE_OFFSET"), "declares field SHORT_BASE_OFFSET");
        check(fs.contains("SHORT_SIZE"), "declares field SHORT_SIZE");
        check(fs.contains("classDataCache"), "declares field classDataCache");
        check(fs.contains("currentSegmentStart"), "declares field currentSegmentStart");
        check(fs.contains("dbg"), "declares field dbg");
        check(fs.contains("fos"), "declares field fos");
        check(fs.contains("objectHeap"), "declares field objectHeap");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("symTbl"), "declares field symTbl");
        check(fs.contains("useSegmentedHeapDump"), "declares field useSegmentedHeapDump");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
