/*
 * @test
 * @summary sun.jvm.hotspot.memory.Generation conformance: hierarchy and declared members via reflection.
 * @run main GenerationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GenerationTest {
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
        Class<?> c = load("sun.jvm.hotspot.memory.Generation");
        check(c.getName().equals("sun.jvm.hotspot.memory.Generation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("capacity"), "declares capacity");
        check(ms.contains("contiguousAvailable"), "declares contiguousAvailable");
        check(ms.contains("free"), "declares free");
        check(ms.contains("getStatRecord"), "declares getStatRecord");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("invocations"), "declares invocations");
        check(ms.contains("isIn"), "declares isIn");
        check(ms.contains("isInReserved"), "declares isInReserved");
        check(ms.contains("kind"), "declares kind");
        check(ms.contains("level"), "declares level");
        check(ms.contains("name"), "declares name");
        check(ms.contains("nameForEnum"), "declares nameForEnum");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("reserved"), "declares reserved");
        check(ms.contains("spaceIterate"), "declares spaceIterate");
        check(ms.contains("spec"), "declares spec");
        check(ms.contains("used"), "declares used");
        check(ms.contains("usedRegion"), "declares usedRegion");
        check(ms.contains("virtualSpace"), "declares virtualSpace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("K"), "declares field K");
        check(fs.contains("NAME_CONCURRENT_MARK_SWEEP"), "declares field NAME_CONCURRENT_MARK_SWEEP");
        check(fs.contains("NAME_DEF_NEW"), "declares field NAME_DEF_NEW");
        check(fs.contains("NAME_MARK_SWEEP_COMPACT"), "declares field NAME_MARK_SWEEP_COMPACT");
        check(fs.contains("NAME_OTHER"), "declares field NAME_OTHER");
        check(fs.contains("NAME_PAR_NEW"), "declares field NAME_PAR_NEW");
        check(fs.contains("invocationField"), "declares field invocationField");
        check(fs.contains("levelField"), "declares field levelField");
        check(fs.contains("reservedFieldOffset"), "declares field reservedFieldOffset");
        check(fs.contains("statRecordField"), "declares field statRecordField");
        check(fs.contains("virtualSpaceFieldOffset"), "declares field virtualSpaceFieldOffset");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
