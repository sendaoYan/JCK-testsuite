/*
 * @test
 * @summary sun.jvm.hotspot.interpreter.BytecodeLoadConstant conformance: hierarchy and declared members via reflection.
 * @run main BytecodeLoadConstantTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BytecodeLoadConstantTest {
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
        Class<?> c = load("sun.jvm.hotspot.interpreter.BytecodeLoadConstant");
        check(c.getName().equals("sun.jvm.hotspot.interpreter.BytecodeLoadConstant"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.interpreter.Bytecode"), "superclass sun.jvm.hotspot.interpreter.Bytecode");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("at"), "declares at");
        check(ms.contains("atCheck"), "declares atCheck");
        check(ms.contains("cacheIndex"), "declares cacheIndex");
        check(ms.contains("getCachedConstant"), "declares getCachedConstant");
        check(ms.contains("getConstantValue"), "declares getConstantValue");
        check(ms.contains("getKlass"), "declares getKlass");
        check(ms.contains("hasCacheIndex"), "declares hasCacheIndex");
        check(ms.contains("isKlassConstant"), "declares isKlassConstant");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("poolIndex"), "declares poolIndex");
        check(ms.contains("rawIndex"), "declares rawIndex");
        check(ms.contains("resultType"), "declares resultType");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("verify"), "declares verify");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Method", "int"), "declares ctor(sun.jvm.hotspot.oops.Method,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
