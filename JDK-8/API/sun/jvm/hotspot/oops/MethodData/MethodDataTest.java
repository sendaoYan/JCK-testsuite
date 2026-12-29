/*
 * @test
 * @summary sun.jvm.hotspot.oops.MethodData conformance: hierarchy and declared members via reflection.
 * @run main MethodDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.MethodData");
        check(c.getName().equals("sun.jvm.hotspot.oops.MethodData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Metadata"), "superclass sun.jvm.hotspot.oops.Metadata");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("currentMileage"), "declares currentMileage");
        check(ms.contains("data"), "declares data");
        check(ms.contains("dataAt"), "declares dataAt");
        check(ms.contains("dataSize"), "declares dataSize");
        check(ms.contains("dpToDi"), "declares dpToDi");
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("fetchDataAt"), "declares fetchDataAt");
        check(ms.contains("firstData"), "declares firstData");
        check(ms.contains("firstDi"), "declares firstDi");
        check(ms.contains("formatTrapState"), "declares formatTrapState");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isMethodData"), "declares isMethodData");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("mileageOf"), "declares mileageOf");
        check(ms.contains("nextData"), "declares nextData");
        check(ms.contains("orig"), "declares orig");
        check(ms.contains("outOfBounds"), "declares outOfBounds");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("reasonIsRecordedPerBytecode"), "declares reasonIsRecordedPerBytecode");
        check(ms.contains("trapReasonName"), "declares trapReasonName");
        check(ms.contains("trapStateAddReason"), "declares trapStateAddReason");
        check(ms.contains("trapStateIsRecompiled"), "declares trapStateIsRecompiled");
        check(ms.contains("trapStateReason"), "declares trapStateReason");
        check(ms.contains("trapStateSetRecompiled"), "declares trapStateSetRecompiled");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BciProfileWidth"), "declares field BciProfileWidth");
        check(fs.contains("CompileThreshold"), "declares field CompileThreshold");
        check(fs.contains("Reason_LIMIT"), "declares field Reason_LIMIT");
        check(fs.contains("Reason_RECORDED_LIMIT"), "declares field Reason_RECORDED_LIMIT");
        check(fs.contains("Reason_many"), "declares field Reason_many");
        check(fs.contains("Reason_none"), "declares field Reason_none");
        check(fs.contains("TypeProfileWidth"), "declares field TypeProfileWidth");
        check(fs.contains("baseOffset"), "declares field baseOffset");
        check(fs.contains("cellSize"), "declares field cellSize");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("dataSize"), "declares field dataSize");
        check(fs.contains("dsReasonMask"), "declares field dsReasonMask");
        check(fs.contains("dsRecompileBit"), "declares field dsRecompileBit");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("sizeofMethodDataOopDesc"), "declares field sizeofMethodDataOopDesc");
        check(fs.contains("trapReasonName"), "declares field trapReasonName");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
