/*
 * @test
 * @summary sun.jvm.hotspot.oops.AccessFlags conformance: hierarchy and declared members via reflection.
 * @run main AccessFlagsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AccessFlagsTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.AccessFlags");
        check(c.getName().equals("sun.jvm.hotspot.oops.AccessFlags"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("fieldAccessWatched"), "declares fieldAccessWatched");
        check(ms.contains("fieldHasGenericSignature"), "declares fieldHasGenericSignature");
        check(ms.contains("fieldModificationWatched"), "declares fieldModificationWatched");
        check(ms.contains("getStandardFlags"), "declares getStandardFlags");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("hasCheckedExceptions"), "declares hasCheckedExceptions");
        check(ms.contains("hasFinalizer"), "declares hasFinalizer");
        check(ms.contains("hasJsrs"), "declares hasJsrs");
        check(ms.contains("hasLineNumberTable"), "declares hasLineNumberTable");
        check(ms.contains("hasLocalVariableTable"), "declares hasLocalVariableTable");
        check(ms.contains("hasLoops"), "declares hasLoops");
        check(ms.contains("hasMirandaMethods"), "declares hasMirandaMethods");
        check(ms.contains("hasMonitorBytecodes"), "declares hasMonitorBytecodes");
        check(ms.contains("hasVanillaConstructor"), "declares hasVanillaConstructor");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAnnotation"), "declares isAnnotation");
        check(ms.contains("isBridge"), "declares isBridge");
        check(ms.contains("isCloneable"), "declares isCloneable");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isMonitorMatching"), "declares isMonitorMatching");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isNotOsrCompilable"), "declares isNotOsrCompilable");
        check(ms.contains("isObsolete"), "declares isObsolete");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isSuper"), "declares isSuper");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("isVarArgs"), "declares isVarArgs");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("loopsFlagInit"), "declares loopsFlagInit");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("queuedForCompilation"), "declares queuedForCompilation");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("flags"), "declares field flags");
        check(hasCtor(c, "long"), "declares ctor(long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
