/*
 * @test
 * @summary com.sun.java.accessibility.util.EventQueueMonitor conformance: hierarchy and declared members via reflection.
 * @run main EventQueueMonitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventQueueMonitorTest {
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
        Class<?> c = load("com.sun.java.accessibility.util.EventQueueMonitor");
        check(c.getName().equals("com.sun.java.accessibility.util.EventQueueMonitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.awt.event.AWTEventListener"), "implements java.awt.event.AWTEventListener");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addGUIInitializedListener"), "declares addGUIInitializedListener");
        check(ms.contains("addTopLevelWindow"), "declares addTopLevelWindow");
        check(ms.contains("addTopLevelWindowListener"), "declares addTopLevelWindowListener");
        check(ms.contains("eventDispatched"), "declares eventDispatched");
        check(ms.contains("getAccessibleAt"), "declares getAccessibleAt");
        check(ms.contains("getComponentAt"), "declares getComponentAt");
        check(ms.contains("getCurrentMousePosition"), "declares getCurrentMousePosition");
        check(ms.contains("getShowingComponentAt"), "declares getShowingComponentAt");
        check(ms.contains("getTopLevelWindowWithFocus"), "declares getTopLevelWindowWithFocus");
        check(ms.contains("getTopLevelWindows"), "declares getTopLevelWindows");
        check(ms.contains("isGUIInitialized"), "declares isGUIInitialized");
        check(ms.contains("maybeInitialize"), "declares maybeInitialize");
        check(ms.contains("maybeNotifyAssistiveTechnologies"), "declares maybeNotifyAssistiveTechnologies");
        check(ms.contains("processEvent"), "declares processEvent");
        check(ms.contains("queueComponentEvent"), "declares queueComponentEvent");
        check(ms.contains("removeGUIInitializedListener"), "declares removeGUIInitializedListener");
        check(ms.contains("removeTopLevelWindow"), "declares removeTopLevelWindow");
        check(ms.contains("removeTopLevelWindowListener"), "declares removeTopLevelWindowListener");
        check(ms.contains("updateCurrentMousePosition"), "declares updateCurrentMousePosition");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cedt"), "declares field cedt");
        check(fs.contains("componentEventQueue"), "declares field componentEventQueue");
        check(fs.contains("componentEventQueueLock"), "declares field componentEventQueueLock");
        check(fs.contains("currentMouseComponent"), "declares field currentMouseComponent");
        check(fs.contains("currentMousePosition"), "declares field currentMousePosition");
        check(fs.contains("guiInitialized"), "declares field guiInitialized");
        check(fs.contains("guiInitializedListener"), "declares field guiInitializedListener");
        check(fs.contains("mouseMotionListener"), "declares field mouseMotionListener");
        check(fs.contains("topLevelWindowListener"), "declares field topLevelWindowListener");
        check(fs.contains("topLevelWindowWithFocus"), "declares field topLevelWindowWithFocus");
        check(fs.contains("topLevelWindows"), "declares field topLevelWindows");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
