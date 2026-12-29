/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.elf.ELFSectionHeader conformance: hierarchy and declared members via reflection.
 * @run main ELFSectionHeaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ELFSectionHeaderTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.elf.ELFSectionHeader");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.elf.ELFSectionHeader"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getELFSymbol"), "declares getELFSymbol");
        check(ms.contains("getHashTable"), "declares getHashTable");
        check(ms.contains("getLink"), "declares getLink");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNumberOfSymbols"), "declares getNumberOfSymbols");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getStringTable"), "declares getStringTable");
        check(ms.contains("getType"), "declares getType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DYNAMIC_STRING_TABLE_NAME"), "declares field DYNAMIC_STRING_TABLE_NAME");
        check(fs.contains("FLAG_ALLOC"), "declares field FLAG_ALLOC");
        check(fs.contains("FLAG_EXEC_INSTR"), "declares field FLAG_EXEC_INSTR");
        check(fs.contains("FLAG_MASK"), "declares field FLAG_MASK");
        check(fs.contains("FLAG_WRITE"), "declares field FLAG_WRITE");
        check(fs.contains("NDX_ABS"), "declares field NDX_ABS");
        check(fs.contains("NDX_COMMON"), "declares field NDX_COMMON");
        check(fs.contains("NDX_HIPROC"), "declares field NDX_HIPROC");
        check(fs.contains("NDX_HIRESERVE"), "declares field NDX_HIRESERVE");
        check(fs.contains("NDX_LOPROC"), "declares field NDX_LOPROC");
        check(fs.contains("NDX_LORESERVE"), "declares field NDX_LORESERVE");
        check(fs.contains("NDX_UNDEFINED"), "declares field NDX_UNDEFINED");
        check(fs.contains("STRING_TABLE_NAME"), "declares field STRING_TABLE_NAME");
        check(fs.contains("TYPE_DYNAMIC"), "declares field TYPE_DYNAMIC");
        check(fs.contains("TYPE_DYNSYM"), "declares field TYPE_DYNSYM");
        check(fs.contains("TYPE_HASH"), "declares field TYPE_HASH");
        check(fs.contains("TYPE_HIPROC"), "declares field TYPE_HIPROC");
        check(fs.contains("TYPE_HIUSER"), "declares field TYPE_HIUSER");
        check(fs.contains("TYPE_LOPROC"), "declares field TYPE_LOPROC");
        check(fs.contains("TYPE_LOUSER"), "declares field TYPE_LOUSER");
        check(fs.contains("TYPE_NOBITS"), "declares field TYPE_NOBITS");
        check(fs.contains("TYPE_NOTE"), "declares field TYPE_NOTE");
        check(fs.contains("TYPE_NULL"), "declares field TYPE_NULL");
        check(fs.contains("TYPE_PROGBITS"), "declares field TYPE_PROGBITS");
        check(fs.contains("TYPE_RELO"), "declares field TYPE_RELO");
        check(fs.contains("TYPE_RELO_EXPLICIT"), "declares field TYPE_RELO_EXPLICIT");
        check(fs.contains("TYPE_SHLIB"), "declares field TYPE_SHLIB");
        check(fs.contains("TYPE_STRTBL"), "declares field TYPE_STRTBL");
        check(fs.contains("TYPE_SYMTBL"), "declares field TYPE_SYMTBL");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
