/*
 * @test
 * @summary sun.jvm.hotspot.utilities.PointerLocation conformance: hierarchy and declared members via reflection.
 * @run main PointerLocationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PointerLocationTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.PointerLocation");
        check(c.getName().equals("sun.jvm.hotspot.utilities.PointerLocation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getCodeBlob"), "declares getCodeBlob");
        check(ms.contains("getGeneration"), "declares getGeneration");
        check(ms.contains("getInterpreterCodelet"), "declares getInterpreterCodelet");
        check(ms.contains("getJNIHandleBlock"), "declares getJNIHandleBlock");
        check(ms.contains("getJNIHandleThread"), "declares getJNIHandleThread");
        check(ms.contains("getTLAB"), "declares getTLAB");
        check(ms.contains("getTLABThread"), "declares getTLABThread");
        check(ms.contains("inOtherGen"), "declares inOtherGen");
        check(ms.contains("isInBlobCode"), "declares isInBlobCode");
        check(ms.contains("isInBlobData"), "declares isInBlobData");
        check(ms.contains("isInBlobOops"), "declares isInBlobOops");
        check(ms.contains("isInBlobUnknownLocation"), "declares isInBlobUnknownLocation");
        check(ms.contains("isInCodeCache"), "declares isInCodeCache");
        check(ms.contains("isInHeap"), "declares isInHeap");
        check(ms.contains("isInInterpreter"), "declares isInInterpreter");
        check(ms.contains("isInLocalJNIHandleBlock"), "declares isInLocalJNIHandleBlock");
        check(ms.contains("isInNewGen"), "declares isInNewGen");
        check(ms.contains("isInOldGen"), "declares isInOldGen");
        check(ms.contains("isInStrongGlobalJNIHandleBlock"), "declares isInStrongGlobalJNIHandleBlock");
        check(ms.contains("isInTLAB"), "declares isInTLAB");
        check(ms.contains("isInWeakGlobalJNIHandleBlock"), "declares isInWeakGlobalJNIHandleBlock");
        check(ms.contains("isUnknown"), "declares isUnknown");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addr"), "declares field addr");
        check(fs.contains("blob"), "declares field blob");
        check(fs.contains("gen"), "declares field gen");
        check(fs.contains("handleBlock"), "declares field handleBlock");
        check(fs.contains("handleThread"), "declares field handleThread");
        check(fs.contains("heap"), "declares field heap");
        check(fs.contains("inBlobCode"), "declares field inBlobCode");
        check(fs.contains("inBlobData"), "declares field inBlobData");
        check(fs.contains("inBlobOops"), "declares field inBlobOops");
        check(fs.contains("inBlobUnknownLocation"), "declares field inBlobUnknownLocation");
        check(fs.contains("inCodeCache"), "declares field inCodeCache");
        check(fs.contains("inInterpreter"), "declares field inInterpreter");
        check(fs.contains("inLocalJNIHandleBlock"), "declares field inLocalJNIHandleBlock");
        check(fs.contains("inStrongGlobalJNIHandleBlock"), "declares field inStrongGlobalJNIHandleBlock");
        check(fs.contains("inTLAB"), "declares field inTLAB");
        check(fs.contains("inWeakGlobalJNIHandleBlock"), "declares field inWeakGlobalJNIHandleBlock");
        check(fs.contains("interpreterCodelet"), "declares field interpreterCodelet");
        check(fs.contains("tlab"), "declares field tlab");
        check(fs.contains("tlabThread"), "declares field tlabThread");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
