/*
 * @test
 * @summary sun.jvm.hotspot.debugger.proc.ProcDebugger conformance: hierarchy and declared members via reflection.
 * @run main ProcDebuggerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ProcDebuggerTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.proc.ProcDebugger");
        check(c.getName().equals("sun.jvm.hotspot.debugger.proc.ProcDebugger"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.JVMDebugger"), "implements sun.jvm.hotspot.debugger.JVMDebugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addressValueToString"), "declares addressValueToString");
        check(ms.contains("demangle"), "declares demangle");
        check(ms.contains("getAddressValue"), "declares getAddressValue");
        check(ms.contains("getLoadObjectList"), "declares getLoadObjectList");
        check(ms.contains("getMachineDescription"), "declares getMachineDescription");
        check(ms.contains("getThreadIntegerRegisterSet"), "declares getThreadIntegerRegisterSet");
        check(ms.contains("getThreadList"), "declares getThreadList");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("newAddress"), "declares newAddress");
        check(ms.contains("readAddress"), "declares readAddress");
        check(ms.contains("readCInteger"), "declares readCInteger");
        check(ms.contains("readCompKlassAddress"), "declares readCompKlassAddress");
        check(ms.contains("readCompOopAddress"), "declares readCompOopAddress");
        check(ms.contains("readCompOopHandle"), "declares readCompOopHandle");
        check(ms.contains("readJBoolean"), "declares readJBoolean");
        check(ms.contains("readJByte"), "declares readJByte");
        check(ms.contains("readJChar"), "declares readJChar");
        check(ms.contains("readJDouble"), "declares readJDouble");
        check(ms.contains("readJFloat"), "declares readJFloat");
        check(ms.contains("readJInt"), "declares readJInt");
        check(ms.contains("readJLong"), "declares readJLong");
        check(ms.contains("readJShort"), "declares readJShort");
        check(ms.contains("readOopHandle"), "declares readOopHandle");
        check(ms.contains("topFrameForThread"), "declares topFrameForThread");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
