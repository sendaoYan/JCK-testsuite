/*
 * @test
 * @summary com.sun.jdi.request.EventRequestManager conformance: hierarchy and declared members via reflection.
 * @run main EventRequestManagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class EventRequestManagerTest {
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
        Class<?> c = load("com.sun.jdi.request.EventRequestManager");
        check(c.getName().equals("com.sun.jdi.request.EventRequestManager"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.Mirror"), "implements com.sun.jdi.Mirror");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accessWatchpointRequests"), "declares accessWatchpointRequests");
        check(ms.contains("breakpointRequests"), "declares breakpointRequests");
        check(ms.contains("classPrepareRequests"), "declares classPrepareRequests");
        check(ms.contains("classUnloadRequests"), "declares classUnloadRequests");
        check(ms.contains("createAccessWatchpointRequest"), "declares createAccessWatchpointRequest");
        check(ms.contains("createBreakpointRequest"), "declares createBreakpointRequest");
        check(ms.contains("createClassPrepareRequest"), "declares createClassPrepareRequest");
        check(ms.contains("createClassUnloadRequest"), "declares createClassUnloadRequest");
        check(ms.contains("createExceptionRequest"), "declares createExceptionRequest");
        check(ms.contains("createMethodEntryRequest"), "declares createMethodEntryRequest");
        check(ms.contains("createMethodExitRequest"), "declares createMethodExitRequest");
        check(ms.contains("createModificationWatchpointRequest"), "declares createModificationWatchpointRequest");
        check(ms.contains("createMonitorContendedEnterRequest"), "declares createMonitorContendedEnterRequest");
        check(ms.contains("createMonitorContendedEnteredRequest"), "declares createMonitorContendedEnteredRequest");
        check(ms.contains("createMonitorWaitRequest"), "declares createMonitorWaitRequest");
        check(ms.contains("createMonitorWaitedRequest"), "declares createMonitorWaitedRequest");
        check(ms.contains("createStepRequest"), "declares createStepRequest");
        check(ms.contains("createThreadDeathRequest"), "declares createThreadDeathRequest");
        check(ms.contains("createThreadStartRequest"), "declares createThreadStartRequest");
        check(ms.contains("createVMDeathRequest"), "declares createVMDeathRequest");
        check(ms.contains("deleteAllBreakpoints"), "declares deleteAllBreakpoints");
        check(ms.contains("deleteEventRequest"), "declares deleteEventRequest");
        check(ms.contains("deleteEventRequests"), "declares deleteEventRequests");
        check(ms.contains("exceptionRequests"), "declares exceptionRequests");
        check(ms.contains("methodEntryRequests"), "declares methodEntryRequests");
        check(ms.contains("methodExitRequests"), "declares methodExitRequests");
        check(ms.contains("modificationWatchpointRequests"), "declares modificationWatchpointRequests");
        check(ms.contains("monitorContendedEnterRequests"), "declares monitorContendedEnterRequests");
        check(ms.contains("monitorContendedEnteredRequests"), "declares monitorContendedEnteredRequests");
        check(ms.contains("monitorWaitRequests"), "declares monitorWaitRequests");
        check(ms.contains("monitorWaitedRequests"), "declares monitorWaitedRequests");
        check(ms.contains("stepRequests"), "declares stepRequests");
        check(ms.contains("threadDeathRequests"), "declares threadDeathRequests");
        check(ms.contains("threadStartRequests"), "declares threadStartRequests");
        check(ms.contains("vmDeathRequests"), "declares vmDeathRequests");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
