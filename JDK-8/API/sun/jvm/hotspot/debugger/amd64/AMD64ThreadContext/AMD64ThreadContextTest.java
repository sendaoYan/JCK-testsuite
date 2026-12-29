/*
 * @test
 * @summary sun.jvm.hotspot.debugger.amd64.AMD64ThreadContext conformance: hierarchy and declared members via reflection.
 * @run main AMD64ThreadContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AMD64ThreadContextTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.amd64.AMD64ThreadContext");
        check(c.getName().equals("sun.jvm.hotspot.debugger.amd64.AMD64ThreadContext"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.ThreadContext"), "implements sun.jvm.hotspot.debugger.ThreadContext");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getNumRegisters"), "declares getNumRegisters");
        check(ms.contains("getRegister"), "declares getRegister");
        check(ms.contains("getRegisterAsAddress"), "declares getRegisterAsAddress");
        check(ms.contains("getRegisterName"), "declares getRegisterName");
        check(ms.contains("getTopFrame"), "declares getTopFrame");
        check(ms.contains("setRegister"), "declares setRegister");
        check(ms.contains("setRegisterAsAddress"), "declares setRegisterAsAddress");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CS"), "declares field CS");
        check(fs.contains("DS"), "declares field DS");
        check(fs.contains("ERR"), "declares field ERR");
        check(fs.contains("ES"), "declares field ES");
        check(fs.contains("FS"), "declares field FS");
        check(fs.contains("FSBASE"), "declares field FSBASE");
        check(fs.contains("GS"), "declares field GS");
        check(fs.contains("GSBASE"), "declares field GSBASE");
        check(fs.contains("NPRGREG"), "declares field NPRGREG");
        check(fs.contains("R10"), "declares field R10");
        check(fs.contains("R11"), "declares field R11");
        check(fs.contains("R12"), "declares field R12");
        check(fs.contains("R13"), "declares field R13");
        check(fs.contains("R14"), "declares field R14");
        check(fs.contains("R15"), "declares field R15");
        check(fs.contains("R8"), "declares field R8");
        check(fs.contains("R9"), "declares field R9");
        check(fs.contains("RAX"), "declares field RAX");
        check(fs.contains("RBP"), "declares field RBP");
        check(fs.contains("RBX"), "declares field RBX");
        check(fs.contains("RCX"), "declares field RCX");
        check(fs.contains("RDI"), "declares field RDI");
        check(fs.contains("RDX"), "declares field RDX");
        check(fs.contains("RFL"), "declares field RFL");
        check(fs.contains("RIP"), "declares field RIP");
        check(fs.contains("RSI"), "declares field RSI");
        check(fs.contains("RSP"), "declares field RSP");
        check(fs.contains("SS"), "declares field SS");
        check(fs.contains("TRAPNO"), "declares field TRAPNO");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("regNames"), "declares field regNames");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
