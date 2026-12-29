/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.elf.ELFHeader conformance: hierarchy and declared members via reflection.
 * @run main ELFHeaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ELFHeaderTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.elf.ELFHeader");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.elf.ELFHeader"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArch"), "declares getArch");
        check(ms.contains("getDynamicStringTable"), "declares getDynamicStringTable");
        check(ms.contains("getDynamicSymbolTableSection"), "declares getDynamicSymbolTableSection");
        check(ms.contains("getELFSymbol"), "declares getELFSymbol");
        check(ms.contains("getFileType"), "declares getFileType");
        check(ms.contains("getHashTable"), "declares getHashTable");
        check(ms.contains("getNumberOfSectionHeaders"), "declares getNumberOfSectionHeaders");
        check(ms.contains("getSectionHeader"), "declares getSectionHeader");
        check(ms.contains("getSectionHeaderSize"), "declares getSectionHeaderSize");
        check(ms.contains("getSectionHeaderStringTable"), "declares getSectionHeaderStringTable");
        check(ms.contains("getStringTable"), "declares getStringTable");
        check(ms.contains("getSymbolTableSection"), "declares getSymbolTableSection");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARCH_68k"), "declares field ARCH_68k");
        check(fs.contains("ARCH_88k"), "declares field ARCH_88k");
        check(fs.contains("ARCH_ATT"), "declares field ARCH_ATT");
        check(fs.contains("ARCH_MIPS"), "declares field ARCH_MIPS");
        check(fs.contains("ARCH_NONE"), "declares field ARCH_NONE");
        check(fs.contains("ARCH_SPARC"), "declares field ARCH_SPARC");
        check(fs.contains("ARCH_i386"), "declares field ARCH_i386");
        check(fs.contains("ARCH_i860"), "declares field ARCH_i860");
        check(fs.contains("FT_CORE"), "declares field FT_CORE");
        check(fs.contains("FT_DYN"), "declares field FT_DYN");
        check(fs.contains("FT_EXEC"), "declares field FT_EXEC");
        check(fs.contains("FT_HICPROC"), "declares field FT_HICPROC");
        check(fs.contains("FT_LOCPROC"), "declares field FT_LOCPROC");
        check(fs.contains("FT_NONE"), "declares field FT_NONE");
        check(fs.contains("FT_REL"), "declares field FT_REL");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
