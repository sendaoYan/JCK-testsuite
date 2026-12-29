/*
 * @test
 * @summary sun.jvm.hotspot.oops.OopUtilities conformance: hierarchy and declared members via reflection.
 * @run main OopUtilitiesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OopUtilitiesTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.OopUtilities");
        check(c.getName().equals("sun.jvm.hotspot.oops.OopUtilities"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.jdi.JVMTIThreadState"), "implements sun.jvm.hotspot.jdi.JVMTIThreadState");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("abstractOwnableSynchronizerGetOwnerThread"), "declares abstractOwnableSynchronizerGetOwnerThread");
        check(ms.contains("charArrayToString"), "declares charArrayToString");
        check(ms.contains("escapeString"), "declares escapeString");
        check(ms.contains("initAbsOwnSyncFields"), "declares initAbsOwnSyncFields");
        check(ms.contains("initThreadFields"), "declares initThreadFields");
        check(ms.contains("initThreadGroupFields"), "declares initThreadGroupFields");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("stringOopToEscapedString"), "declares stringOopToEscapedString");
        check(ms.contains("stringOopToString"), "declares stringOopToString");
        check(ms.contains("threadGroupOopGetGroups"), "declares threadGroupOopGetGroups");
        check(ms.contains("threadGroupOopGetName"), "declares threadGroupOopGetName");
        check(ms.contains("threadGroupOopGetParent"), "declares threadGroupOopGetParent");
        check(ms.contains("threadGroupOopGetThreads"), "declares threadGroupOopGetThreads");
        check(ms.contains("threadOopGetJavaThread"), "declares threadOopGetJavaThread");
        check(ms.contains("threadOopGetName"), "declares threadOopGetName");
        check(ms.contains("threadOopGetParkBlocker"), "declares threadOopGetParkBlocker");
        check(ms.contains("threadOopGetTID"), "declares threadOopGetTID");
        check(ms.contains("threadOopGetThreadGroup"), "declares threadOopGetThreadGroup");
        check(ms.contains("threadOopGetThreadStatus"), "declares threadOopGetThreadStatus");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("THREAD_STATUS_NEW"), "declares field THREAD_STATUS_NEW");
        check(fs.contains("absOwnSyncOwnerThreadField"), "declares field absOwnSyncOwnerThreadField");
        check(fs.contains("countField"), "declares field countField");
        check(fs.contains("offsetField"), "declares field offsetField");
        check(fs.contains("threadEETopField"), "declares field threadEETopField");
        check(fs.contains("threadGroupField"), "declares field threadGroupField");
        check(fs.contains("threadGroupGroupsField"), "declares field threadGroupGroupsField");
        check(fs.contains("threadGroupNGroupsField"), "declares field threadGroupNGroupsField");
        check(fs.contains("threadGroupNThreadsField"), "declares field threadGroupNThreadsField");
        check(fs.contains("threadGroupNameField"), "declares field threadGroupNameField");
        check(fs.contains("threadGroupParentField"), "declares field threadGroupParentField");
        check(fs.contains("threadGroupThreadsField"), "declares field threadGroupThreadsField");
        check(fs.contains("threadNameField"), "declares field threadNameField");
        check(fs.contains("threadParkBlockerField"), "declares field threadParkBlockerField");
        check(fs.contains("threadStatusField"), "declares field threadStatusField");
        check(fs.contains("threadTIDField"), "declares field threadTIDField");
        check(fs.contains("valueField"), "declares field valueField");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
