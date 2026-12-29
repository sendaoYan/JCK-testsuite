/*
 * @test
 * @summary jdk.nashorn.internal.lookup.MethodHandleFactory conformance: hierarchy and declared members via reflection.
 * @run main MethodHandleFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodHandleFactoryTest {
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
        Class<?> c = load("jdk.nashorn.internal.lookup.MethodHandleFactory");
        check(c.getName().equals("jdk.nashorn.internal.lookup.MethodHandleFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDebugPrintout"), "declares addDebugPrintout");
        check(ms.contains("argString"), "declares argString");
        check(ms.contains("err"), "declares err");
        check(ms.contains("getFunctionality"), "declares getFunctionality");
        check(ms.contains("stacktrace"), "declares stacktrace");
        check(ms.contains("stripName"), "declares stripName");
        check(ms.contains("traceArgs"), "declares traceArgs");
        check(ms.contains("traceReturn"), "declares traceReturn");
        check(ms.contains("traceReturnVoid"), "declares traceReturnVoid");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FUNC"), "declares field FUNC");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("PRINT_STACKTRACE"), "declares field PRINT_STACKTRACE");
        check(fs.contains("PUBLIC_LOOKUP"), "declares field PUBLIC_LOOKUP");
        check(fs.contains("TRACE"), "declares field TRACE");
        check(fs.contains("TRACE_LEVEL"), "declares field TRACE_LEVEL");
        check(fs.contains("TRACE_RETURN"), "declares field TRACE_RETURN");
        check(fs.contains("TRACE_RETURN_VOID"), "declares field TRACE_RETURN_VOID");
        check(fs.contains("VOID_TAG"), "declares field VOID_TAG");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
