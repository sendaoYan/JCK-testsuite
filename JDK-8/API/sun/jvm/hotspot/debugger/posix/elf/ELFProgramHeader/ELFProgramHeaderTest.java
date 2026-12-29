/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.elf.ELFProgramHeader conformance: hierarchy and declared members via reflection.
 * @run main ELFProgramHeaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ELFProgramHeaderTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.elf.ELFProgramHeader");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.elf.ELFProgramHeader"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getType"), "declares getType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("TYPE_DYNAMIC"), "declares field TYPE_DYNAMIC");
        check(fs.contains("TYPE_HIPROC"), "declares field TYPE_HIPROC");
        check(fs.contains("TYPE_INTERP"), "declares field TYPE_INTERP");
        check(fs.contains("TYPE_LOAD"), "declares field TYPE_LOAD");
        check(fs.contains("TYPE_LOPROC"), "declares field TYPE_LOPROC");
        check(fs.contains("TYPE_NOTE"), "declares field TYPE_NOTE");
        check(fs.contains("TYPE_NULL"), "declares field TYPE_NULL");
        check(fs.contains("TYPE_PHDR"), "declares field TYPE_PHDR");
        check(fs.contains("TYPE_SHLIB"), "declares field TYPE_SHLIB");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
