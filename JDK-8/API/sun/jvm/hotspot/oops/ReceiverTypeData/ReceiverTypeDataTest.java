/*
 * @test
 * @summary sun.jvm.hotspot.oops.ReceiverTypeData conformance: hierarchy and declared members via reflection.
 * @run main ReceiverTypeDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ReceiverTypeDataTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ReceiverTypeData");
        check(c.getName().equals("sun.jvm.hotspot.oops.ReceiverTypeData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.CounterData"), "superclass sun.jvm.hotspot.oops.CounterData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("cellCount"), "declares cellCount");
        check(ms.contains("isReceivertypedata"), "declares isReceivertypedata");
        check(ms.contains("printDataOn"), "declares printDataOn");
        check(ms.contains("printReceiverDataOn"), "declares printReceiverDataOn");
        check(ms.contains("receiver"), "declares receiver");
        check(ms.contains("receiverCellIndex"), "declares receiverCellIndex");
        check(ms.contains("receiverCount"), "declares receiverCount");
        check(ms.contains("receiverCountCellIndex"), "declares receiverCountCellIndex");
        check(ms.contains("receiverCountOffset"), "declares receiverCountOffset");
        check(ms.contains("receiverOffset"), "declares receiverOffset");
        check(ms.contains("receiverTypeDataSize"), "declares receiverTypeDataSize");
        check(ms.contains("receiverUnchecked"), "declares receiverUnchecked");
        check(ms.contains("rowLimit"), "declares rowLimit");
        check(ms.contains("staticCellCount"), "declares staticCellCount");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("count0Offset"), "declares field count0Offset");
        check(fs.contains("receiver0Offset"), "declares field receiver0Offset");
        check(fs.contains("receiverTypeRowCellCount"), "declares field receiverTypeRowCellCount");
        check(hasCtor(c, "sun.jvm.hotspot.oops.DataLayout"), "declares ctor(sun.jvm.hotspot.oops.DataLayout)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
