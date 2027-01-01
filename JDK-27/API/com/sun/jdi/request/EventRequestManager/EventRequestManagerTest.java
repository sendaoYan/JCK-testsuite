/*
 * @test
 * @summary com.sun.jdi.request.EventRequestManager conformance: white-box structure + black-box behavior.
 * @modules jdk.compiler
 * @run main EventRequestManagerTest
 */

import com.sun.jdi.*;
import com.sun.jdi.connect.*;
import com.sun.jdi.connect.spi.*;
import com.sun.jdi.event.*;
import com.sun.jdi.request.*;
import java.util.*;

public class EventRequestManagerTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    // ---------- shared JPDA harness ----------
    static java.nio.file.Path TMP;
    static Process PROC;
    static com.sun.jdi.event.EventSet PENDING;

    static final String TARGET_SRC =
        "public class Target implements Runnable {\n" +
        "    public static int VALUE = 42;\n" +
        "    public static final String GREETING = \"hello\";\n" +
        "    public String name = \"world\";\n" +
        "    public int count = 7;\n" +
        "    private static volatile boolean ready = false;\n" +
        "    public Target() { count = 10; }\n" +
        "    public Target(String n) { name = n; }\n" +
        "    public int add(int a, int b) { int sum = a + b; return sum; }\n" +
        "    public static int multiply(int a, int b) { return a * b; }\n" +
        "    public void run() { }\n" +
        "    public static void main(String[] args) {\n" +
        "        Target t = new Target();\n" +
        "        int local = 1;\n" +
        "        while (!ready) { Thread.onSpinWait(); }\n" +
        "        int x = t.add(local, VALUE);\n" +
        "        System.out.println(\"x=\" + x);\n" +
        "    }\n" +
        "}\n";

    static VirtualMachine launchTarget() throws Exception {
        TMP = java.nio.file.Files.createTempDirectory("jdi-t8-");
        java.nio.file.Path src = TMP.resolve("Target.java");
        java.nio.file.Files.write(src, TARGET_SRC.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        javax.tools.JavaCompiler jc = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (jc == null) throw new RuntimeException("no system java compiler");
        int rc = jc.run(null, null, null, "-g", "-nowarn", "-d", TMP.toString(), src.toString());
        if (rc != 0) throw new RuntimeException("debuggee compile failed rc=" + rc);
        VirtualMachineManager vmm = Bootstrap.virtualMachineManager();
        LaunchingConnector lc = null;
        for (LaunchingConnector c : vmm.launchingConnectors())
            if (c.name().equals("com.sun.jdi.CommandLineLaunch")) lc = c;
        if (lc == null) throw new RuntimeException("no CommandLineLaunch connector");
        java.util.Map<String, Connector.Argument> args = lc.defaultArguments();
        args.get("main").setValue("Target");
        String quote = args.get("quote").value();
        args.get("options").setValue("-cp " + quote + TMP + quote);
        VirtualMachine vm = lc.launch(args);
        PROC = vm.process();
        return vm;
    }

    static ReferenceType waitPrepared(VirtualMachine vm) throws Exception {
        EventRequestManager erm = vm.eventRequestManager();
        ClassPrepareRequest cpr = erm.createClassPrepareRequest();
        cpr.addClassFilter("Target");
        cpr.setSuspendPolicy(EventRequest.SUSPEND_ALL);
        cpr.enable();
        vm.resume();
        EventQueue q = vm.eventQueue();
        long deadline = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < deadline) {
            EventSet es = q.remove(1500);
            if (es == null) continue;
            ReferenceType found = null;
            for (Event e : es)
                if (e instanceof ClassPrepareEvent && ((ClassPrepareEvent) e).referenceType().name().equals("Target"))
                    found = ((ClassPrepareEvent) e).referenceType();
            if (found != null) { PENDING = es; return found; }
            es.resume();
        }
        throw new RuntimeException("timed out waiting for Target class prepare");
    }

    static ThreadReference suspendedMain(VirtualMachine vm) throws Exception {
        vm.suspend();
        for (ThreadReference t : vm.allThreads())
            if (t.name().equals("main")) return t;
        throw new RuntimeException("no main thread");
    }

    static StackFrame suspendedMainFrame(VirtualMachine vm) throws Exception {
        if (PENDING != null) { EventSet p = PENDING; PENDING = null; try { p.resume(); } catch (Throwable t) {} }
        vm.resume();
        for (int attempt = 0; attempt < 2000; attempt++) {
            vm.suspend();
            ThreadReference main = null;
            for (ThreadReference t : vm.allThreads())
                if (t.name().equals("main")) main = t;
            if (main != null) {
                for (StackFrame sf : main.frames())
                    if (sf.location().method().name().equals("main")) return sf;
            }
            vm.resume();
            Thread.yield();
        }
        throw new RuntimeException("main frame never reached");
    }

    static void cleanup(VirtualMachine vm) {
        if (PENDING != null) { try { PENDING.resume(); } catch (Throwable t) {} }
        try { vm.resume(); } catch (Throwable t) {}
        try { vm.dispose(); } catch (Throwable t) {}
        if (PROC != null) {
            try { PROC.waitFor(5, java.util.concurrent.TimeUnit.SECONDS); } catch (Throwable t) {}
            if (PROC.isAlive()) PROC.destroyForcibly();
        }
        if (TMP != null) { try { deleteRecursive(TMP); } catch (Throwable t) {} }
    }

    static void deleteRecursive(java.nio.file.Path p) throws Exception {
        try (java.util.stream.Stream<java.nio.file.Path> walk = java.nio.file.Files.walk(p)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(x -> { try { java.nio.file.Files.delete(x); } catch (Exception e) {} });
        }
    }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("com.sun.jdi.request.EventRequestManager");
        check(c.isInterface(), "isInterface");
        Set<String> si = new HashSet<>();
        for (Class<?> i : c.getInterfaces()) si.add(i.getName());
        check(si.size() == 1, "direct interface count");
        check(si.contains("com.sun.jdi.Mirror"), "extends com.sun.jdi.Mirror");
        Set<String> dm = methodNames(c);
        check(dm.contains("createClassPrepareRequest"), "method createClassPrepareRequest");
        check(dm.contains("createClassUnloadRequest"), "method createClassUnloadRequest");
        check(dm.contains("createThreadStartRequest"), "method createThreadStartRequest");
        check(dm.contains("createThreadDeathRequest"), "method createThreadDeathRequest");
        check(dm.contains("createExceptionRequest"), "method createExceptionRequest");
        check(dm.contains("createMethodEntryRequest"), "method createMethodEntryRequest");
        check(dm.contains("createMethodExitRequest"), "method createMethodExitRequest");
        check(dm.contains("createMonitorContendedEnterRequest"), "method createMonitorContendedEnterRequest");
        check(dm.contains("createMonitorContendedEnteredRequest"), "method createMonitorContendedEnteredRequest");
        check(dm.contains("createMonitorWaitRequest"), "method createMonitorWaitRequest");
        check(dm.contains("createMonitorWaitedRequest"), "method createMonitorWaitedRequest");
        check(dm.contains("createStepRequest"), "method createStepRequest");
        check(dm.contains("createBreakpointRequest"), "method createBreakpointRequest");
        check(dm.contains("createAccessWatchpointRequest"), "method createAccessWatchpointRequest");
        check(dm.contains("createModificationWatchpointRequest"), "method createModificationWatchpointRequest");
        check(dm.contains("createVMDeathRequest"), "method createVMDeathRequest");
        check(dm.contains("deleteEventRequest"), "method deleteEventRequest");
        check(dm.contains("deleteEventRequests"), "method deleteEventRequests");
        check(dm.contains("deleteAllBreakpoints"), "method deleteAllBreakpoints");
        check(dm.contains("stepRequests"), "method stepRequests");
        check(dm.contains("classPrepareRequests"), "method classPrepareRequests");
        check(dm.contains("classUnloadRequests"), "method classUnloadRequests");
        check(dm.contains("threadStartRequests"), "method threadStartRequests");
        check(dm.contains("threadDeathRequests"), "method threadDeathRequests");
        check(dm.contains("exceptionRequests"), "method exceptionRequests");
        check(dm.contains("breakpointRequests"), "method breakpointRequests");
        check(dm.contains("accessWatchpointRequests"), "method accessWatchpointRequests");
        check(dm.contains("modificationWatchpointRequests"), "method modificationWatchpointRequests");
        check(dm.contains("methodEntryRequests"), "method methodEntryRequests");
        check(dm.contains("methodExitRequests"), "method methodExitRequests");
        check(dm.contains("monitorContendedEnterRequests"), "method monitorContendedEnterRequests");
        check(dm.contains("monitorContendedEnteredRequests"), "method monitorContendedEnteredRequests");
        check(dm.contains("monitorWaitRequests"), "method monitorWaitRequests");
        check(dm.contains("monitorWaitedRequests"), "method monitorWaitedRequests");
        check(dm.contains("vmDeathRequests"), "method vmDeathRequests");
    }

    static Set<String> methodNames(Class<?> c) {
        Set<String> s = new HashSet<>();
        for (java.lang.reflect.Method m : c.getDeclaredMethods()) s.add(m.getName());
        return s;
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        VirtualMachine vm = null;
        try {
            vm = launchTarget();
            EventRequestManager erm = vm.eventRequestManager();
            check(erm != null, "non-null");
            check(erm.virtualMachine() == vm, "virtualMachine");
            ClassPrepareRequest cpr = erm.createClassPrepareRequest();
            check(cpr != null, "createClassPrepareRequest");
            check(erm.createClassUnloadRequest() != null, "createClassUnloadRequest");
            check(erm.createThreadStartRequest() != null, "createThreadStartRequest");
            check(erm.createThreadDeathRequest() != null, "createThreadDeathRequest");
            check(erm.createMethodEntryRequest() != null, "createMethodEntryRequest");
            check(erm.createMethodExitRequest() != null, "createMethodExitRequest");
            check(erm.createMonitorContendedEnterRequest() != null, "createMonitorContendedEnterRequest");
            check(erm.createMonitorContendedEnteredRequest() != null, "createMonitorContendedEnteredRequest");
            check(erm.createMonitorWaitRequest() != null, "createMonitorWaitRequest");
            check(erm.createMonitorWaitedRequest() != null, "createMonitorWaitedRequest");
            check(erm.createVMDeathRequest() != null, "createVMDeathRequest");
            check(erm.breakpointRequests() != null, "breakpointRequests returns non-null list");
            check(erm.classPrepareRequests().size() >= 1, "classPrepareRequests includes cpr");
            erm.deleteEventRequest(cpr);
            check(true, "deleteEventRequest callable");

        } finally { cleanup(vm); }

    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
