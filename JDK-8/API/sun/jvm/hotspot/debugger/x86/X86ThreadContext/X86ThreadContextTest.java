/*
 * @test
 * @summary sun.jvm.hotspot.debugger.x86.X86ThreadContext conformance: hierarchy and declared members via reflection.
 * @run main X86ThreadContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class X86ThreadContextTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.x86.X86ThreadContext");
        check(c.getName().equals("sun.jvm.hotspot.debugger.x86.X86ThreadContext"), "binary name");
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
        check(fs.contains("DR0"), "declares field DR0");
        check(fs.contains("DR1"), "declares field DR1");
        check(fs.contains("DR2"), "declares field DR2");
        check(fs.contains("DR3"), "declares field DR3");
        check(fs.contains("DR6"), "declares field DR6");
        check(fs.contains("DR7"), "declares field DR7");
        check(fs.contains("DS"), "declares field DS");
        check(fs.contains("EAX"), "declares field EAX");
        check(fs.contains("EBP"), "declares field EBP");
        check(fs.contains("EBX"), "declares field EBX");
        check(fs.contains("ECX"), "declares field ECX");
        check(fs.contains("EDI"), "declares field EDI");
        check(fs.contains("EDX"), "declares field EDX");
        check(fs.contains("EFL"), "declares field EFL");
        check(fs.contains("EIP"), "declares field EIP");
        check(fs.contains("ERR"), "declares field ERR");
        check(fs.contains("ES"), "declares field ES");
        check(fs.contains("ESI"), "declares field ESI");
        check(fs.contains("ESP"), "declares field ESP");
        check(fs.contains("FP"), "declares field FP");
        check(fs.contains("FS"), "declares field FS");
        check(fs.contains("GS"), "declares field GS");
        check(fs.contains("NPRGREG"), "declares field NPRGREG");
        check(fs.contains("PC"), "declares field PC");
        check(fs.contains("PS"), "declares field PS");
        check(fs.contains("R0"), "declares field R0");
        check(fs.contains("R1"), "declares field R1");
        check(fs.contains("SP"), "declares field SP");
        check(fs.contains("SS"), "declares field SS");
        check(fs.contains("TRAPNO"), "declares field TRAPNO");
        check(fs.contains("UESP"), "declares field UESP");
        check(fs.contains("data"), "declares field data");
        check(fs.contains("regNames"), "declares field regNames");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
