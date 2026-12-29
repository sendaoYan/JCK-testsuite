/*
 * @test
 * @summary com.sun.tools.example.debug.tty.EventHandler conformance: hierarchy and declared members via reflection.
 * @run main EventHandlerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventHandlerTest {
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
        Class<?> c = load("com.sun.tools.example.debug.tty.EventHandler");
        check(c.getName().equals("com.sun.tools.example.debug.tty.EventHandler"), "binary name");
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
        check(ms.contains("breakpointEvent"), "declares breakpointEvent");
        check(ms.contains("classPrepareEvent"), "declares classPrepareEvent");
        check(ms.contains("classUnloadEvent"), "declares classUnloadEvent");
        check(ms.contains("eventThread"), "declares eventThread");
        check(ms.contains("exceptionEvent"), "declares exceptionEvent");
        check(ms.contains("fieldWatchEvent"), "declares fieldWatchEvent");
        check(ms.contains("handleDisconnectedException"), "declares handleDisconnectedException");
        check(ms.contains("handleEvent"), "declares handleEvent");
        check(ms.contains("handleExitEvent"), "declares handleExitEvent");
        check(ms.contains("methodEntryEvent"), "declares methodEntryEvent");
        check(ms.contains("methodExitEvent"), "declares methodExitEvent");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setCurrentThread"), "declares setCurrentThread");
        check(ms.contains("shutdown"), "declares shutdown");
        check(ms.contains("stepEvent"), "declares stepEvent");
        check(ms.contains("threadDeathEvent"), "declares threadDeathEvent");
        check(ms.contains("threadStartEvent"), "declares threadStartEvent");
        check(ms.contains("vmDeathEvent"), "declares vmDeathEvent");
        check(ms.contains("vmDisconnectEvent"), "declares vmDisconnectEvent");
        check(ms.contains("vmStartEvent"), "declares vmStartEvent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("completed"), "declares field completed");
        check(fs.contains("connected"), "declares field connected");
        check(fs.contains("notifier"), "declares field notifier");
        check(fs.contains("shutdownMessageKey"), "declares field shutdownMessageKey");
        check(fs.contains("stopOnVMStart"), "declares field stopOnVMStart");
        check(fs.contains("thread"), "declares field thread");
        check(fs.contains("vmDied"), "declares field vmDied");
        check(hasCtor(c, "com.sun.tools.example.debug.tty.EventNotifier", "boolean"), "declares ctor(com.sun.tools.example.debug.tty.EventNotifier,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
