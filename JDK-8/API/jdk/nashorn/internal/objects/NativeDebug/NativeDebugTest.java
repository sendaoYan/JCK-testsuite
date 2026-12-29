/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeDebug conformance: hierarchy and declared members via reflection.
 * @run main NativeDebugTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeDebugTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeDebug");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeDebug"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("addRuntimeEvent"), "declares addRuntimeEvent");
        check(ms.contains("clearRuntimeEvents"), "declares clearRuntimeEvents");
        check(ms.contains("diffPropertyMaps"), "declares diffPropertyMaps");
        check(ms.contains("dumpCounters"), "declares dumpCounters");
        check(ms.contains("equalWithoutType"), "declares equalWithoutType");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("expandEventQueueCapacity"), "declares expandEventQueueCapacity");
        check(ms.contains("getArrayData"), "declares getArrayData");
        check(ms.contains("getArrayDataClass"), "declares getArrayDataClass");
        check(ms.contains("getClass"), "declares getClass");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getEvent"), "declares getEvent");
        check(ms.contains("getEventQueue"), "declares getEventQueue");
        check(ms.contains("getEventQueueCapacity"), "declares getEventQueueCapacity");
        check(ms.contains("getLastRuntimeEvent"), "declares getLastRuntimeEvent");
        check(ms.contains("getListenerCount"), "declares getListenerCount");
        check(ms.contains("getRuntimeEvents"), "declares getRuntimeEvents");
        check(ms.contains("identical"), "declares identical");
        check(ms.contains("map"), "declares map");
        check(ms.contains("removeRuntimeEvent"), "declares removeRuntimeEvent");
        check(ms.contains("setEventQueueCapacity"), "declares setEventQueueCapacity");
        check(ms.contains("toIdentString"), "declares toIdentString");
        check(ms.contains("toJavaString"), "declares toJavaString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("EVENT_QUEUE"), "declares field EVENT_QUEUE");
        check(fs.contains("EVENT_QUEUE_CAPACITY"), "declares field EVENT_QUEUE_CAPACITY");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
