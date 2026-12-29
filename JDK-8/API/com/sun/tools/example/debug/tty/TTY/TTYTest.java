/*
 * @test
 * @summary com.sun.tools.example.debug.tty.TTY conformance: hierarchy and declared members via reflection.
 * @run main TTYTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TTYTest {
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
        Class<?> c = load("com.sun.tools.example.debug.tty.TTY");
        check(c.getName().equals("com.sun.tools.example.debug.tty.TTY"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.example.debug.tty.EventNotifier"), "implements com.sun.tools.example.debug.tty.EventNotifier");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addArgument"), "declares addArgument");
        check(ms.contains("addressToSocketArgs"), "declares addressToSocketArgs");
        check(ms.contains("breakpointEvent"), "declares breakpointEvent");
        check(ms.contains("classPrepareEvent"), "declares classPrepareEvent");
        check(ms.contains("classUnloadEvent"), "declares classUnloadEvent");
        check(ms.contains("exceptionEvent"), "declares exceptionEvent");
        check(ms.contains("executeCommand"), "declares executeCommand");
        check(ms.contains("fieldWatchEvent"), "declares fieldWatchEvent");
        check(ms.contains("hasWhitespace"), "declares hasWhitespace");
        check(ms.contains("help"), "declares help");
        check(ms.contains("isCommand"), "declares isCommand");
        check(ms.contains("isDisconnectCmd"), "declares isDisconnectCmd");
        check(ms.contains("isReadOnlyCmd"), "declares isReadOnlyCmd");
        check(ms.contains("isShuttingDown"), "declares isShuttingDown");
        check(ms.contains("main"), "declares main");
        check(ms.contains("methodEntryEvent"), "declares methodEntryEvent");
        check(ms.contains("methodExitEvent"), "declares methodExitEvent");
        check(ms.contains("monitorCommand"), "declares monitorCommand");
        check(ms.contains("printBaseLocation"), "declares printBaseLocation");
        check(ms.contains("printCurrentLocation"), "declares printCurrentLocation");
        check(ms.contains("printLocationOfEvent"), "declares printLocationOfEvent");
        check(ms.contains("readCommand"), "declares readCommand");
        check(ms.contains("readCommandFile"), "declares readCommandFile");
        check(ms.contains("readStartupCommandFile"), "declares readStartupCommandFile");
        check(ms.contains("receivedEvent"), "declares receivedEvent");
        check(ms.contains("setShuttingDown"), "declares setShuttingDown");
        check(ms.contains("stepEvent"), "declares stepEvent");
        check(ms.contains("supportsSharedMemory"), "declares supportsSharedMemory");
        check(ms.contains("threadDeathEvent"), "declares threadDeathEvent");
        check(ms.contains("threadStartEvent"), "declares threadStartEvent");
        check(ms.contains("unmonitorCommand"), "declares unmonitorCommand");
        check(ms.contains("usage"), "declares usage");
        check(ms.contains("usageError"), "declares usageError");
        check(ms.contains("vmDeathEvent"), "declares vmDeathEvent");
        check(ms.contains("vmDisconnectEvent"), "declares vmDisconnectEvent");
        check(ms.contains("vmInterrupted"), "declares vmInterrupted");
        check(ms.contains("vmStartEvent"), "declares vmStartEvent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("commandList"), "declares field commandList");
        check(fs.contains("handler"), "declares field handler");
        check(fs.contains("monitorCommands"), "declares field monitorCommands");
        check(fs.contains("monitorCount"), "declares field monitorCount");
        check(fs.contains("progname"), "declares field progname");
        check(fs.contains("shuttingDown"), "declares field shuttingDown");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
