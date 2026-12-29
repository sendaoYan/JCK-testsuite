/*
 * @test
 * @summary sun.jvm.hotspot.jdi.StackFrameImpl conformance: hierarchy and declared members via reflection.
 * @run main StackFrameImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StackFrameImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.StackFrameImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.StackFrameImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.MirrorImpl"), "superclass sun.jvm.hotspot.jdi.MirrorImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.StackFrame"), "implements com.sun.jdi.StackFrame");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createVisibleVariables"), "declares createVisibleVariables");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getArgumentValues"), "declares getArgumentValues");
        check(ms.contains("getJavaVFrame"), "declares getJavaVFrame");
        check(ms.contains("getSlotValue"), "declares getSlotValue");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("location"), "declares location");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("thisObject"), "declares thisObject");
        check(ms.contains("thread"), "declares thread");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("validateStackFrame"), "declares validateStackFrame");
        check(ms.contains("visibleVariableByName"), "declares visibleVariableByName");
        check(ms.contains("visibleVariables"), "declares visibleVariables");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("isValid"), "declares field isValid");
        check(fs.contains("location"), "declares field location");
        check(fs.contains("saFrame"), "declares field saFrame");
        check(fs.contains("thisObject"), "declares field thisObject");
        check(fs.contains("thread"), "declares field thread");
        check(fs.contains("visibleVariables"), "declares field visibleVariables");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.jdi.ThreadReferenceImpl", "sun.jvm.hotspot.runtime.JavaVFrame"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.jdi.ThreadReferenceImpl,sun.jvm.hotspot.runtime.JavaVFrame)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
