/*
 * @test
 * @summary sun.jvm.hotspot.debugger.DebuggerUtilities conformance: hierarchy and declared members via reflection.
 * @run main DebuggerUtilitiesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebuggerUtilitiesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.DebuggerUtilities");
        check(c.getName().equals("sun.jvm.hotspot.debugger.DebuggerUtilities"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressValueToString"), "declares addressValueToString");
        check(ms.contains("byteSwap"), "declares byteSwap");
        check(ms.contains("cIntegerToData"), "declares cIntegerToData");
        check(ms.contains("charToNibble"), "declares charToNibble");
        check(ms.contains("checkAlignment"), "declares checkAlignment");
        check(ms.contains("checkDataContents"), "declares checkDataContents");
        check(ms.contains("dataToAddressValue"), "declares dataToAddressValue");
        check(ms.contains("dataToCInteger"), "declares dataToCInteger");
        check(ms.contains("dataToJBoolean"), "declares dataToJBoolean");
        check(ms.contains("dataToJByte"), "declares dataToJByte");
        check(ms.contains("dataToJChar"), "declares dataToJChar");
        check(ms.contains("dataToJDouble"), "declares dataToJDouble");
        check(ms.contains("dataToJFloat"), "declares dataToJFloat");
        check(ms.contains("dataToJInt"), "declares dataToJInt");
        check(ms.contains("dataToJLong"), "declares dataToJLong");
        check(ms.contains("dataToJShort"), "declares dataToJShort");
        check(ms.contains("jbooleanToData"), "declares jbooleanToData");
        check(ms.contains("jbyteToData"), "declares jbyteToData");
        check(ms.contains("jcharToData"), "declares jcharToData");
        check(ms.contains("jdoubleToData"), "declares jdoubleToData");
        check(ms.contains("jfloatToData"), "declares jfloatToData");
        check(ms.contains("jintToData"), "declares jintToData");
        check(ms.contains("jlongToData"), "declares jlongToData");
        check(ms.contains("jshortToData"), "declares jshortToData");
        check(ms.contains("rawDataToJLong"), "declares rawDataToJLong");
        check(ms.contains("scanAddress"), "declares scanAddress");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addressSize"), "declares field addressSize");
        check(fs.contains("isBigEndian"), "declares field isBigEndian");
        check(hasCtor(c, "long", "boolean"), "declares ctor(long,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
