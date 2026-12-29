/*
 * @test
 * @summary sun.jvm.hotspot.ci.ciMethodData conformance: hierarchy and declared members via reflection.
 * @run main ciMethodDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ciMethodDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.ci.ciMethodData");
        check(c.getName().equals("sun.jvm.hotspot.ci.ciMethodData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.ci.ciMetadata"), "superclass sun.jvm.hotspot.ci.ciMetadata");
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
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("nextData"), "declares nextData");
        check(ms.contains("orig"), "declares orig");
        check(ms.contains("outOfBounds"), "declares outOfBounds");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("state"), "declares state");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("argLocalField"), "declares field argLocalField");
        check(fs.contains("argReturnedField"), "declares field argReturnedField");
        check(fs.contains("argStackField"), "declares field argStackField");
        check(fs.contains("currentMileageField"), "declares field currentMileageField");
        check(fs.contains("dataField"), "declares field dataField");
        check(fs.contains("dataSizeField"), "declares field dataSizeField");
        check(fs.contains("eflagsField"), "declares field eflagsField");
        check(fs.contains("extraDataSizeField"), "declares field extraDataSizeField");
        check(fs.contains("hintDiField"), "declares field hintDiField");
        check(fs.contains("origField"), "declares field origField");
        check(fs.contains("sizeofMethodDataOopDesc"), "declares field sizeofMethodDataOopDesc");
        check(fs.contains("stateField"), "declares field stateField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
