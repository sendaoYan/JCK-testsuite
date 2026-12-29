/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolTypes conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50SymbolTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50SymbolTypesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolTypes");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolTypes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("S_ALIGN"), "declares field S_ALIGN");
        check(fs.contains("S_BLOCK32"), "declares field S_BLOCK32");
        check(fs.contains("S_BPREL32"), "declares field S_BPREL32");
        check(fs.contains("S_CEXMODEL32"), "declares field S_CEXMODEL32");
        check(fs.contains("S_COBOLUDT"), "declares field S_COBOLUDT");
        check(fs.contains("S_COBOLUDT2"), "declares field S_COBOLUDT2");
        check(fs.contains("S_COMPILE"), "declares field S_COMPILE");
        check(fs.contains("S_CONSTANT"), "declares field S_CONSTANT");
        check(fs.contains("S_CVRESERVE"), "declares field S_CVRESERVE");
        check(fs.contains("S_DATAREF"), "declares field S_DATAREF");
        check(fs.contains("S_END"), "declares field S_END");
        check(fs.contains("S_ENDARG"), "declares field S_ENDARG");
        check(fs.contains("S_ENTRYTHIS"), "declares field S_ENTRYTHIS");
        check(fs.contains("S_GDATA32"), "declares field S_GDATA32");
        check(fs.contains("S_GPROC32"), "declares field S_GPROC32");
        check(fs.contains("S_GPROCMIPS"), "declares field S_GPROCMIPS");
        check(fs.contains("S_GTHREAD32"), "declares field S_GTHREAD32");
        check(fs.contains("S_LABEL32"), "declares field S_LABEL32");
        check(fs.contains("S_LDATA32"), "declares field S_LDATA32");
        check(fs.contains("S_LPROC32"), "declares field S_LPROC32");
        check(fs.contains("S_LPROCMIPS"), "declares field S_LPROCMIPS");
        check(fs.contains("S_LTHREAD32"), "declares field S_LTHREAD32");
        check(fs.contains("S_MANYREG"), "declares field S_MANYREG");
        check(fs.contains("S_MANYREG2"), "declares field S_MANYREG2");
        check(fs.contains("S_OBJNAME"), "declares field S_OBJNAME");
        check(fs.contains("S_PROCREF"), "declares field S_PROCREF");
        check(fs.contains("S_PUB32"), "declares field S_PUB32");
        check(fs.contains("S_REGISTER"), "declares field S_REGISTER");
        check(fs.contains("S_REGREL32"), "declares field S_REGREL32");
        check(fs.contains("S_RETURN"), "declares field S_RETURN");
        check(fs.contains("S_SKIP"), "declares field S_SKIP");
        check(fs.contains("S_SSEARCH"), "declares field S_SSEARCH");
        check(fs.contains("S_THUNK32"), "declares field S_THUNK32");
        check(fs.contains("S_UDT"), "declares field S_UDT");
        check(fs.contains("S_VFTTABLE32"), "declares field S_VFTTABLE32");
        check(fs.contains("S_WITH32"), "declares field S_WITH32");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
