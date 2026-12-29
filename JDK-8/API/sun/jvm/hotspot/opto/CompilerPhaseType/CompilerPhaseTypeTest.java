/*
 * @test
 * @summary sun.jvm.hotspot.opto.CompilerPhaseType conformance: hierarchy and declared members via reflection.
 * @run main CompilerPhaseTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompilerPhaseTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.opto.CompilerPhaseType");
        check(c.getName().equals("sun.jvm.hotspot.opto.CompilerPhaseType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("value"), "declares value");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PHASE_AFTER_BEAUTIFY_LOOPS"), "declares field PHASE_AFTER_BEAUTIFY_LOOPS");
        check(fs.contains("PHASE_AFTER_CLOOPS"), "declares field PHASE_AFTER_CLOOPS");
        check(fs.contains("PHASE_AFTER_EA"), "declares field PHASE_AFTER_EA");
        check(fs.contains("PHASE_AFTER_PARSING"), "declares field PHASE_AFTER_PARSING");
        check(fs.contains("PHASE_AFTER_STRINGOPTS"), "declares field PHASE_AFTER_STRINGOPTS");
        check(fs.contains("PHASE_BEFORE_BEAUTIFY_LOOPS"), "declares field PHASE_BEFORE_BEAUTIFY_LOOPS");
        check(fs.contains("PHASE_BEFORE_CLOOPS"), "declares field PHASE_BEFORE_CLOOPS");
        check(fs.contains("PHASE_BEFORE_MATCHING"), "declares field PHASE_BEFORE_MATCHING");
        check(fs.contains("PHASE_BEFORE_REMOVEUSELESS"), "declares field PHASE_BEFORE_REMOVEUSELESS");
        check(fs.contains("PHASE_BEFORE_STRINGOPTS"), "declares field PHASE_BEFORE_STRINGOPTS");
        check(fs.contains("PHASE_CPP1"), "declares field PHASE_CPP1");
        check(fs.contains("PHASE_END"), "declares field PHASE_END");
        check(fs.contains("PHASE_FAILURE"), "declares field PHASE_FAILURE");
        check(fs.contains("PHASE_FINAL_CODE"), "declares field PHASE_FINAL_CODE");
        check(fs.contains("PHASE_GLOBAL_CODE_MOTION"), "declares field PHASE_GLOBAL_CODE_MOTION");
        check(fs.contains("PHASE_INCREMENTAL_BOXING_INLINE"), "declares field PHASE_INCREMENTAL_BOXING_INLINE");
        check(fs.contains("PHASE_INCREMENTAL_INLINE"), "declares field PHASE_INCREMENTAL_INLINE");
        check(fs.contains("PHASE_ITER_GVN1"), "declares field PHASE_ITER_GVN1");
        check(fs.contains("PHASE_ITER_GVN2"), "declares field PHASE_ITER_GVN2");
        check(fs.contains("PHASE_ITER_GVN_AFTER_EA"), "declares field PHASE_ITER_GVN_AFTER_EA");
        check(fs.contains("PHASE_ITER_GVN_AFTER_ELIMINATION"), "declares field PHASE_ITER_GVN_AFTER_ELIMINATION");
        check(fs.contains("PHASE_NUM_TYPES"), "declares field PHASE_NUM_TYPES");
        check(fs.contains("PHASE_OPTIMIZE_FINISHED"), "declares field PHASE_OPTIMIZE_FINISHED");
        check(fs.contains("PHASE_PHASEIDEALLOOP1"), "declares field PHASE_PHASEIDEALLOOP1");
        check(fs.contains("PHASE_PHASEIDEALLOOP2"), "declares field PHASE_PHASEIDEALLOOP2");
        check(fs.contains("PHASE_PHASEIDEALLOOP3"), "declares field PHASE_PHASEIDEALLOOP3");
        check(fs.contains("PHASE_PHASEIDEALLOOP_ITERATIONS"), "declares field PHASE_PHASEIDEALLOOP_ITERATIONS");
        check(fs.contains("PHASE_PHASEIDEAL_BEFORE_EA"), "declares field PHASE_PHASEIDEAL_BEFORE_EA");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
