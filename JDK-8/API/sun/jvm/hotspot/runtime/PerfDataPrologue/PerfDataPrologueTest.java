/*
 * @test
 * @summary sun.jvm.hotspot.runtime.PerfDataPrologue conformance: hierarchy and declared members via reflection.
 * @run main PerfDataPrologueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PerfDataPrologueTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.PerfDataPrologue");
        check(c.getName().equals("sun.jvm.hotspot.runtime.PerfDataPrologue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accessible"), "declares accessible");
        check(ms.contains("byteOrder"), "declares byteOrder");
        check(ms.contains("entryOffset"), "declares entryOffset");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("magic"), "declares magic");
        check(ms.contains("majorVersion"), "declares majorVersion");
        check(ms.contains("modTimeStamp"), "declares modTimeStamp");
        check(ms.contains("numEntries"), "declares numEntries");
        check(ms.contains("overflow"), "declares overflow");
        check(ms.contains("used"), "declares used");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessibleField"), "declares field accessibleField");
        check(fs.contains("byteOrderField"), "declares field byteOrderField");
        check(fs.contains("entryOffsetField"), "declares field entryOffsetField");
        check(fs.contains("magicField"), "declares field magicField");
        check(fs.contains("majorVersionField"), "declares field majorVersionField");
        check(fs.contains("minorVersionField"), "declares field minorVersionField");
        check(fs.contains("modTimeStampField"), "declares field modTimeStampField");
        check(fs.contains("numEntriesField"), "declares field numEntriesField");
        check(fs.contains("overflowField"), "declares field overflowField");
        check(fs.contains("usedField"), "declares field usedField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
