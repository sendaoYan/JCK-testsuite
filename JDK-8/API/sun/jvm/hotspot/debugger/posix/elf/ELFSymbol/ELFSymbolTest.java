/*
 * @test
 * @summary sun.jvm.hotspot.debugger.posix.elf.ELFSymbol conformance: hierarchy and declared members via reflection.
 * @run main ELFSymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ELFSymbolTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.posix.elf.ELFSymbol");
        check(c.getName().equals("sun.jvm.hotspot.debugger.posix.elf.ELFSymbol"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getBinding"), "declares getBinding");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BINDING_GLOBAL"), "declares field BINDING_GLOBAL");
        check(fs.contains("BINDING_HIPROC"), "declares field BINDING_HIPROC");
        check(fs.contains("BINDING_LOCAL"), "declares field BINDING_LOCAL");
        check(fs.contains("BINDING_LOPROC"), "declares field BINDING_LOPROC");
        check(fs.contains("BINDING_WEAK"), "declares field BINDING_WEAK");
        check(fs.contains("TYPE_FILE"), "declares field TYPE_FILE");
        check(fs.contains("TYPE_FUNCTION"), "declares field TYPE_FUNCTION");
        check(fs.contains("TYPE_HIPROC"), "declares field TYPE_HIPROC");
        check(fs.contains("TYPE_LOPROC"), "declares field TYPE_LOPROC");
        check(fs.contains("TYPE_NOOBJECT"), "declares field TYPE_NOOBJECT");
        check(fs.contains("TYPE_OBJECT"), "declares field TYPE_OBJECT");
        check(fs.contains("TYPE_SECTION"), "declares field TYPE_SECTION");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
