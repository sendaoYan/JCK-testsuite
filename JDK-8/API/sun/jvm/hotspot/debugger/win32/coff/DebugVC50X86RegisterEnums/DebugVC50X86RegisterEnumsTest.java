/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50X86RegisterEnums conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50X86RegisterEnumsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50X86RegisterEnumsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50X86RegisterEnums");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50X86RegisterEnums"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AH"), "declares field AH");
        check(fs.contains("AL"), "declares field AL");
        check(fs.contains("AX"), "declares field AX");
        check(fs.contains("BH"), "declares field BH");
        check(fs.contains("BL"), "declares field BL");
        check(fs.contains("BP"), "declares field BP");
        check(fs.contains("BX"), "declares field BX");
        check(fs.contains("CH"), "declares field CH");
        check(fs.contains("CL"), "declares field CL");
        check(fs.contains("CONTROL"), "declares field CONTROL");
        check(fs.contains("CR0"), "declares field CR0");
        check(fs.contains("CR1"), "declares field CR1");
        check(fs.contains("CR2"), "declares field CR2");
        check(fs.contains("CR3"), "declares field CR3");
        check(fs.contains("CS"), "declares field CS");
        check(fs.contains("CX"), "declares field CX");
        check(fs.contains("DH"), "declares field DH");
        check(fs.contains("DI"), "declares field DI");
        check(fs.contains("DL"), "declares field DL");
        check(fs.contains("DR0"), "declares field DR0");
        check(fs.contains("DR1"), "declares field DR1");
        check(fs.contains("DR2"), "declares field DR2");
        check(fs.contains("DR3"), "declares field DR3");
        check(fs.contains("DR4"), "declares field DR4");
        check(fs.contains("DR5"), "declares field DR5");
        check(fs.contains("DR6"), "declares field DR6");
        check(fs.contains("DR7"), "declares field DR7");
        check(fs.contains("DS"), "declares field DS");
        check(fs.contains("DX"), "declares field DX");
        check(fs.contains("EAX"), "declares field EAX");
        check(fs.contains("EBP"), "declares field EBP");
        check(fs.contains("EBX"), "declares field EBX");
        check(fs.contains("ECX"), "declares field ECX");
        check(fs.contains("EDI"), "declares field EDI");
        check(fs.contains("EDX"), "declares field EDX");
        check(fs.contains("EFLAGS"), "declares field EFLAGS");
        check(fs.contains("EIP"), "declares field EIP");
        check(fs.contains("ES"), "declares field ES");
        check(fs.contains("ESI"), "declares field ESI");
        check(fs.contains("ESP"), "declares field ESP");
        check(fs.contains("FLAGS"), "declares field FLAGS");
        check(fs.contains("FPCS"), "declares field FPCS");
        check(fs.contains("FPDO"), "declares field FPDO");
        check(fs.contains("FPDS"), "declares field FPDS");
        check(fs.contains("FPEDO"), "declares field FPEDO");
        check(fs.contains("FPEIP"), "declares field FPEIP");
        check(fs.contains("FPIP"), "declares field FPIP");
        check(fs.contains("FS"), "declares field FS");
        check(fs.contains("GS"), "declares field GS");
        check(fs.contains("IP"), "declares field IP");
        check(fs.contains("ISEM"), "declares field ISEM");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("QUOTE"), "declares field QUOTE");
        check(fs.contains("SI"), "declares field SI");
        check(fs.contains("SP"), "declares field SP");
        check(fs.contains("SS"), "declares field SS");
        check(fs.contains("ST0"), "declares field ST0");
        check(fs.contains("ST1"), "declares field ST1");
        check(fs.contains("ST2"), "declares field ST2");
        check(fs.contains("ST3"), "declares field ST3");
        check(fs.contains("ST4"), "declares field ST4");
        check(fs.contains("ST5"), "declares field ST5");
        check(fs.contains("ST6"), "declares field ST6");
        check(fs.contains("ST7"), "declares field ST7");
        check(fs.contains("STATUS"), "declares field STATUS");
        check(fs.contains("TAG"), "declares field TAG");
        check(fs.contains("TEMP"), "declares field TEMP");
        check(fs.contains("TEMPH"), "declares field TEMPH");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
