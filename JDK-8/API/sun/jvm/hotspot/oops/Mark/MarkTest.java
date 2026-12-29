/*
 * @test
 * @summary sun.jvm.hotspot.oops.Mark conformance: hierarchy and declared members via reflection.
 * @run main MarkTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MarkTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Mark");
        check(c.getName().equals("sun.jvm.hotspot.oops.Mark"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("age"), "declares age");
        check(ms.contains("biasedLocker"), "declares biasedLocker");
        check(ms.contains("displacedMarkHelper"), "declares displacedMarkHelper");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("hasBiasPattern"), "declares hasBiasPattern");
        check(ms.contains("hasDisplacedMarkHelper"), "declares hasDisplacedMarkHelper");
        check(ms.contains("hasLocker"), "declares hasLocker");
        check(ms.contains("hasMonitor"), "declares hasMonitor");
        check(ms.contains("hasNoHash"), "declares hasNoHash");
        check(ms.contains("hash"), "declares hash");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isBeingInflated"), "declares isBeingInflated");
        check(ms.contains("isBiasedAnonymously"), "declares isBiasedAnonymously");
        check(ms.contains("isCmsFreeChunk"), "declares isCmsFreeChunk");
        check(ms.contains("isLocked"), "declares isLocked");
        check(ms.contains("isMarked"), "declares isMarked");
        check(ms.contains("isUnlocked"), "declares isUnlocked");
        check(ms.contains("locker"), "declares locker");
        check(ms.contains("monitor"), "declares monitor");
        check(ms.contains("mustBePreserved"), "declares mustBePreserved");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("value"), "declares value");
        check(ms.contains("valueAsAddress"), "declares valueAsAddress");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ageBits"), "declares field ageBits");
        check(fs.contains("ageMask"), "declares field ageMask");
        check(fs.contains("ageMaskInPlace"), "declares field ageMaskInPlace");
        check(fs.contains("ageShift"), "declares field ageShift");
        check(fs.contains("biasedLockAlignment"), "declares field biasedLockAlignment");
        check(fs.contains("biasedLockBitInPlace"), "declares field biasedLockBitInPlace");
        check(fs.contains("biasedLockBits"), "declares field biasedLockBits");
        check(fs.contains("biasedLockMask"), "declares field biasedLockMask");
        check(fs.contains("biasedLockMaskInPlace"), "declares field biasedLockMaskInPlace");
        check(fs.contains("biasedLockPattern"), "declares field biasedLockPattern");
        check(fs.contains("biasedLockShift"), "declares field biasedLockShift");
        check(fs.contains("cmsMask"), "declares field cmsMask");
        check(fs.contains("cmsShift"), "declares field cmsShift");
        check(fs.contains("hashBits"), "declares field hashBits");
        check(fs.contains("hashMask"), "declares field hashMask");
        check(fs.contains("hashMaskInPlace"), "declares field hashMaskInPlace");
        check(fs.contains("hashShift"), "declares field hashShift");
        check(fs.contains("lockBits"), "declares field lockBits");
        check(fs.contains("lockMask"), "declares field lockMask");
        check(fs.contains("lockMaskInPlace"), "declares field lockMaskInPlace");
        check(fs.contains("lockShift"), "declares field lockShift");
        check(fs.contains("lockedValue"), "declares field lockedValue");
        check(fs.contains("markField"), "declares field markField");
        check(fs.contains("markedValue"), "declares field markedValue");
        check(fs.contains("maxAge"), "declares field maxAge");
        check(fs.contains("maxHashBits"), "declares field maxHashBits");
        check(fs.contains("monitorValue"), "declares field monitorValue");
        check(fs.contains("noHash"), "declares field noHash");
        check(fs.contains("noHashInPlace"), "declares field noHashInPlace");
        check(fs.contains("noLockInPlace"), "declares field noLockInPlace");
        check(fs.contains("sizeShift"), "declares field sizeShift");
        check(fs.contains("unlockedValue"), "declares field unlockedValue");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
