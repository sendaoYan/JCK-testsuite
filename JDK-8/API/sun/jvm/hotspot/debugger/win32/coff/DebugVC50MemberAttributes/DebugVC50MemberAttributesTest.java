/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50MemberAttributes conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50MemberAttributesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50MemberAttributesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50MemberAttributes");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50MemberAttributes"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MEMATTR_ACCESS_MASK"), "declares field MEMATTR_ACCESS_MASK");
        check(fs.contains("MEMATTR_ACCESS_NO_PROTECTION"), "declares field MEMATTR_ACCESS_NO_PROTECTION");
        check(fs.contains("MEMATTR_ACCESS_PRIVATE"), "declares field MEMATTR_ACCESS_PRIVATE");
        check(fs.contains("MEMATTR_ACCESS_PROTECTED"), "declares field MEMATTR_ACCESS_PROTECTED");
        check(fs.contains("MEMATTR_ACCESS_PUBLIC"), "declares field MEMATTR_ACCESS_PUBLIC");
        check(fs.contains("MEMATTR_COMPGENX_MASK"), "declares field MEMATTR_COMPGENX_MASK");
        check(fs.contains("MEMATTR_MPROP_FRIEND"), "declares field MEMATTR_MPROP_FRIEND");
        check(fs.contains("MEMATTR_MPROP_INTRODUCING_VIRTUAL"), "declares field MEMATTR_MPROP_INTRODUCING_VIRTUAL");
        check(fs.contains("MEMATTR_MPROP_MASK"), "declares field MEMATTR_MPROP_MASK");
        check(fs.contains("MEMATTR_MPROP_PURE_INTRODUCING_VIRTUAL"), "declares field MEMATTR_MPROP_PURE_INTRODUCING_VIRTUAL");
        check(fs.contains("MEMATTR_MPROP_PURE_VIRTUAL"), "declares field MEMATTR_MPROP_PURE_VIRTUAL");
        check(fs.contains("MEMATTR_MPROP_STATIC"), "declares field MEMATTR_MPROP_STATIC");
        check(fs.contains("MEMATTR_MPROP_VANILLA"), "declares field MEMATTR_MPROP_VANILLA");
        check(fs.contains("MEMATTR_MPROP_VIRTUAL"), "declares field MEMATTR_MPROP_VIRTUAL");
        check(fs.contains("MEMATTR_NOCONSTRUCT_MASK"), "declares field MEMATTR_NOCONSTRUCT_MASK");
        check(fs.contains("MEMATTR_NOINHERIT_MASK"), "declares field MEMATTR_NOINHERIT_MASK");
        check(fs.contains("MEMATTR_PSEUDO_MASK"), "declares field MEMATTR_PSEUDO_MASK");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
