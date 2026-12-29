/*
 * @test
 * @summary sun.jvm.hotspot.code.CodeBlob conformance: hierarchy and declared members via reflection.
 * @run main CodeBlobTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CodeBlobTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.CodeBlob");
        check(c.getName().equals("sun.jvm.hotspot.code.CodeBlob"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asNMethodOrNull"), "declares asNMethodOrNull");
        check(ms.contains("blobContains"), "declares blobContains");
        check(ms.contains("callerMustGCArguments"), "declares callerMustGCArguments");
        check(ms.contains("codeBegin"), "declares codeBegin");
        check(ms.contains("codeContains"), "declares codeContains");
        check(ms.contains("codeEnd"), "declares codeEnd");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("contentBegin"), "declares contentBegin");
        check(ms.contains("contentContains"), "declares contentContains");
        check(ms.contains("contentEnd"), "declares contentEnd");
        check(ms.contains("dataBegin"), "declares dataBegin");
        check(ms.contains("dataContains"), "declares dataContains");
        check(ms.contains("dataEnd"), "declares dataEnd");
        check(ms.contains("getCodeOffset"), "declares getCodeOffset");
        check(ms.contains("getCodeSize"), "declares getCodeSize");
        check(ms.contains("getContentOffset"), "declares getContentOffset");
        check(ms.contains("getContentSize"), "declares getContentSize");
        check(ms.contains("getDataOffset"), "declares getDataOffset");
        check(ms.contains("getDataSize"), "declares getDataSize");
        check(ms.contains("getFrameSize"), "declares getFrameSize");
        check(ms.contains("getHeaderSize"), "declares getHeaderSize");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOopMapForReturnAddress"), "declares getOopMapForReturnAddress");
        check(ms.contains("getOopMaps"), "declares getOopMaps");
        check(ms.contains("getRelocationOffset"), "declares getRelocationOffset");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("headerBegin"), "declares headerBegin");
        check(ms.contains("headerEnd"), "declares headerEnd");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isAdapterBlob"), "declares isAdapterBlob");
        check(ms.contains("isBufferBlob"), "declares isBufferBlob");
        check(ms.contains("isDeoptimizationStub"), "declares isDeoptimizationStub");
        check(ms.contains("isExceptionStub"), "declares isExceptionStub");
        check(ms.contains("isFrameCompleteAt"), "declares isFrameCompleteAt");
        check(ms.contains("isJavaMethod"), "declares isJavaMethod");
        check(ms.contains("isLockedByVM"), "declares isLockedByVM");
        check(ms.contains("isNMethod"), "declares isNMethod");
        check(ms.contains("isNativeMethod"), "declares isNativeMethod");
        check(ms.contains("isOSRMethod"), "declares isOSRMethod");
        check(ms.contains("isRuntimeStub"), "declares isRuntimeStub");
        check(ms.contains("isSafepointStub"), "declares isSafepointStub");
        check(ms.contains("isUncommonTrapStub"), "declares isUncommonTrapStub");
        check(ms.contains("isZombie"), "declares isZombie");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printComponentsOn"), "declares printComponentsOn");
        check(ms.contains("printOn"), "declares printOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NOT_YET_COMPUTED"), "declares field NOT_YET_COMPUTED");
        check(fs.contains("UNDEFINED"), "declares field UNDEFINED");
        check(fs.contains("codeOffsetField"), "declares field codeOffsetField");
        check(fs.contains("contentOffsetField"), "declares field contentOffsetField");
        check(fs.contains("dataOffsetField"), "declares field dataOffsetField");
        check(fs.contains("frameCompleteOffsetField"), "declares field frameCompleteOffsetField");
        check(fs.contains("frameSizeField"), "declares field frameSizeField");
        check(fs.contains("headerSizeField"), "declares field headerSizeField");
        check(fs.contains("linkOffset"), "declares field linkOffset");
        check(fs.contains("matcherInterpreterFramePointerReg"), "declares field matcherInterpreterFramePointerReg");
        check(fs.contains("nameField"), "declares field nameField");
        check(fs.contains("oopMapsField"), "declares field oopMapsField");
        check(fs.contains("relocationSizeField"), "declares field relocationSizeField");
        check(fs.contains("sizeField"), "declares field sizeField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
