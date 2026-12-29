/*
 * @test
 * @summary sun.jvm.hotspot.jdi.JVMTIThreadState conformance: hierarchy and declared members via reflection.
 * @run main JVMTIThreadStateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JVMTIThreadStateTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.JVMTIThreadState");
        check(c.getName().equals("sun.jvm.hotspot.jdi.JVMTIThreadState"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JVMTI_THREAD_STATE_ALIVE"), "declares field JVMTI_THREAD_STATE_ALIVE");
        check(fs.contains("JVMTI_THREAD_STATE_BLOCKED_ON_MONITOR_ENTER"), "declares field JVMTI_THREAD_STATE_BLOCKED_ON_MONITOR_ENTER");
        check(fs.contains("JVMTI_THREAD_STATE_INTERRUPTED"), "declares field JVMTI_THREAD_STATE_INTERRUPTED");
        check(fs.contains("JVMTI_THREAD_STATE_IN_NATIVE"), "declares field JVMTI_THREAD_STATE_IN_NATIVE");
        check(fs.contains("JVMTI_THREAD_STATE_IN_OBJECT_WAIT"), "declares field JVMTI_THREAD_STATE_IN_OBJECT_WAIT");
        check(fs.contains("JVMTI_THREAD_STATE_PARKED"), "declares field JVMTI_THREAD_STATE_PARKED");
        check(fs.contains("JVMTI_THREAD_STATE_RUNNABLE"), "declares field JVMTI_THREAD_STATE_RUNNABLE");
        check(fs.contains("JVMTI_THREAD_STATE_SLEEPING"), "declares field JVMTI_THREAD_STATE_SLEEPING");
        check(fs.contains("JVMTI_THREAD_STATE_SUSPENDED"), "declares field JVMTI_THREAD_STATE_SUSPENDED");
        check(fs.contains("JVMTI_THREAD_STATE_TERMINATED"), "declares field JVMTI_THREAD_STATE_TERMINATED");
        check(fs.contains("JVMTI_THREAD_STATE_WAITING"), "declares field JVMTI_THREAD_STATE_WAITING");
        check(fs.contains("JVMTI_THREAD_STATE_WAITING_INDEFINITELY"), "declares field JVMTI_THREAD_STATE_WAITING_INDEFINITELY");
        check(fs.contains("JVMTI_THREAD_STATE_WAITING_WITH_TIMEOUT"), "declares field JVMTI_THREAD_STATE_WAITING_WITH_TIMEOUT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
