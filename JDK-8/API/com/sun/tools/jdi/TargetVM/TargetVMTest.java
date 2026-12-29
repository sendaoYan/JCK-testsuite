/*
 * @test
 * @summary com.sun.tools.jdi.TargetVM conformance: hierarchy and declared members via reflection.
 * @run main TargetVMTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TargetVMTest {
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
        Class<?> c = load("com.sun.tools.jdi.TargetVM");
        check(c.getName().equals("com.sun.tools.jdi.TargetVM"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Runnable"), "implements java.lang.Runnable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addEventQueue"), "declares addEventQueue");
        check(ms.contains("controlEventFlow"), "declares controlEventFlow");
        check(ms.contains("dumpPacket"), "declares dumpPacket");
        check(ms.contains("eventController"), "declares eventController");
        check(ms.contains("handleEventCmdSet"), "declares handleEventCmdSet");
        check(ms.contains("handleVMCommand"), "declares handleVMCommand");
        check(ms.contains("notifyDequeueEventSet"), "declares notifyDequeueEventSet");
        check(ms.contains("queueEventSet"), "declares queueEventSet");
        check(ms.contains("run"), "declares run");
        check(ms.contains("send"), "declares send");
        check(ms.contains("start"), "declares start");
        check(ms.contains("stopListening"), "declares stopListening");
        check(ms.contains("waitForReply"), "declares waitForReply");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("OVERLOADED_QUEUE"), "declares field OVERLOADED_QUEUE");
        check(fs.contains("UNDERLOADED_QUEUE"), "declares field UNDERLOADED_QUEUE");
        check(fs.contains("connection"), "declares field connection");
        check(fs.contains("eventController"), "declares field eventController");
        check(fs.contains("eventQueues"), "declares field eventQueues");
        check(fs.contains("eventsHeld"), "declares field eventsHeld");
        check(fs.contains("readerThread"), "declares field readerThread");
        check(fs.contains("shouldListen"), "declares field shouldListen");
        check(fs.contains("vm"), "declares field vm");
        check(fs.contains("waitingQueue"), "declares field waitingQueue");
        check(hasCtor(c, "com.sun.tools.jdi.VirtualMachineImpl", "com.sun.jdi.connect.spi.Connection"), "declares ctor(com.sun.tools.jdi.VirtualMachineImpl,com.sun.jdi.connect.spi.Connection)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
