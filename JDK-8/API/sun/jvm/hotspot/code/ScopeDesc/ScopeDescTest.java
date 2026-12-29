/*
 * @test
 * @summary sun.jvm.hotspot.code.ScopeDesc conformance: hierarchy and declared members via reflection.
 * @run main ScopeDescTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScopeDescTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.ScopeDesc");
        check(c.getName().equals("sun.jvm.hotspot.code.ScopeDesc"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("decodeMonitorValues"), "declares decodeMonitorValues");
        check(ms.contains("decodeObjectValues"), "declares decodeObjectValues");
        check(ms.contains("decodeScopeValues"), "declares decodeScopeValues");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getBCI"), "declares getBCI");
        check(ms.contains("getDecodeOffset"), "declares getDecodeOffset");
        check(ms.contains("getExpressions"), "declares getExpressions");
        check(ms.contains("getLocals"), "declares getLocals");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMonitors"), "declares getMonitors");
        check(ms.contains("getNMethod"), "declares getNMethod");
        check(ms.contains("getObjects"), "declares getObjects");
        check(ms.contains("getReexecute"), "declares getReexecute");
        check(ms.contains("isTop"), "declares isTop");
        check(ms.contains("printValue"), "declares printValue");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("sender"), "declares sender");
        check(ms.contains("streamAt"), "declares streamAt");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bci"), "declares field bci");
        check(fs.contains("code"), "declares field code");
        check(fs.contains("decodeOffset"), "declares field decodeOffset");
        check(fs.contains("expressionsDecodeOffset"), "declares field expressionsDecodeOffset");
        check(fs.contains("localsDecodeOffset"), "declares field localsDecodeOffset");
        check(fs.contains("method"), "declares field method");
        check(fs.contains("monitorsDecodeOffset"), "declares field monitorsDecodeOffset");
        check(fs.contains("objects"), "declares field objects");
        check(fs.contains("reexecute"), "declares field reexecute");
        check(fs.contains("senderDecodeOffset"), "declares field senderDecodeOffset");
        check(hasCtor(c, "sun.jvm.hotspot.code.NMethod", "int", "int", "boolean"), "declares ctor(sun.jvm.hotspot.code.NMethod,int,int,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.code.NMethod", "int", "java.util.List", "boolean"), "declares ctor(sun.jvm.hotspot.code.NMethod,int,java.util.List,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
