/*
 * @test
 * @summary sun.jvm.hotspot.HotSpotAgent conformance: hierarchy and declared members via reflection.
 * @run main HotSpotAgentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HotSpotAgentTest {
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
        Class<?> c = load("sun.jvm.hotspot.HotSpotAgent");
        check(c.getName().equals("sun.jvm.hotspot.HotSpotAgent"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("attach"), "declares attach");
        check(ms.contains("attachDebugger"), "declares attachDebugger");
        check(ms.contains("connectRemoteDebugger"), "declares connectRemoteDebugger");
        check(ms.contains("detach"), "declares detach");
        check(ms.contains("detachInternal"), "declares detachInternal");
        check(ms.contains("getDebugger"), "declares getDebugger");
        check(ms.contains("getTypeDataBase"), "declares getTypeDataBase");
        check(ms.contains("go"), "declares go");
        check(ms.contains("setupDebugger"), "declares setupDebugger");
        check(ms.contains("setupDebuggerAlternate"), "declares setupDebuggerAlternate");
        check(ms.contains("setupDebuggerBsd"), "declares setupDebuggerBsd");
        check(ms.contains("setupDebuggerDarwin"), "declares setupDebuggerDarwin");
        check(ms.contains("setupDebuggerExisting"), "declares setupDebuggerExisting");
        check(ms.contains("setupDebuggerLinux"), "declares setupDebuggerLinux");
        check(ms.contains("setupDebuggerSolaris"), "declares setupDebuggerSolaris");
        check(ms.contains("setupDebuggerWin32"), "declares setupDebuggerWin32");
        check(ms.contains("setupJVMLibNames"), "declares setupJVMLibNames");
        check(ms.contains("setupJVMLibNamesBsd"), "declares setupJVMLibNamesBsd");
        check(ms.contains("setupJVMLibNamesDarwin"), "declares setupJVMLibNamesDarwin");
        check(ms.contains("setupJVMLibNamesLinux"), "declares setupJVMLibNamesLinux");
        check(ms.contains("setupJVMLibNamesSolaris"), "declares setupJVMLibNamesSolaris");
        check(ms.contains("setupJVMLibNamesWin32"), "declares setupJVMLibNamesWin32");
        check(ms.contains("setupVM"), "declares setupVM");
        check(ms.contains("showUsage"), "declares showUsage");
        check(ms.contains("shutdownServer"), "declares shutdownServer");
        check(ms.contains("startServer"), "declares startServer");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CORE_FILE_MODE"), "declares field CORE_FILE_MODE");
        check(fs.contains("PROCESS_MODE"), "declares field PROCESS_MODE");
        check(fs.contains("REMOTE_MODE"), "declares field REMOTE_MODE");
        check(fs.contains("coreFileName"), "declares field coreFileName");
        check(fs.contains("cpu"), "declares field cpu");
        check(fs.contains("db"), "declares field db");
        check(fs.contains("debugServerID"), "declares field debugServerID");
        check(fs.contains("debugger"), "declares field debugger");
        check(fs.contains("isServer"), "declares field isServer");
        check(fs.contains("javaExecutableName"), "declares field javaExecutableName");
        check(fs.contains("jvmLibNames"), "declares field jvmLibNames");
        check(fs.contains("machDesc"), "declares field machDesc");
        check(fs.contains("os"), "declares field os");
        check(fs.contains("pid"), "declares field pid");
        check(fs.contains("serverID"), "declares field serverID");
        check(fs.contains("startupMode"), "declares field startupMode");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
