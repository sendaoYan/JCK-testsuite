/*
 * @test
 * @summary sun.jvm.hotspot.oops.OopPrinter conformance: hierarchy and declared members via reflection.
 * @run main OopPrinterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OopPrinterTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.OopPrinter");
        check(c.getName().equals("sun.jvm.hotspot.oops.OopPrinter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.oops.OopVisitor"), "implements sun.jvm.hotspot.oops.OopVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("doBoolean"), "declares doBoolean");
        check(ms.contains("doByte"), "declares doByte");
        check(ms.contains("doCInt"), "declares doCInt");
        check(ms.contains("doChar"), "declares doChar");
        check(ms.contains("doDouble"), "declares doDouble");
        check(ms.contains("doFloat"), "declares doFloat");
        check(ms.contains("doInt"), "declares doInt");
        check(ms.contains("doLong"), "declares doLong");
        check(ms.contains("doMetadata"), "declares doMetadata");
        check(ms.contains("doOop"), "declares doOop");
        check(ms.contains("doShort"), "declares doShort");
        check(ms.contains("epilogue"), "declares epilogue");
        check(ms.contains("getObj"), "declares getObj");
        check(ms.contains("printField"), "declares printField");
        check(ms.contains("prologue"), "declares prologue");
        check(ms.contains("setObj"), "declares setObj");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("obj"), "declares field obj");
        check(fs.contains("tty"), "declares field tty");
        check(hasCtor(c, "java.io.PrintStream"), "declares ctor(java.io.PrintStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
