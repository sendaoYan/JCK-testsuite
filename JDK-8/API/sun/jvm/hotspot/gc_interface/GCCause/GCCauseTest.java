/*
 * @test
 * @summary sun.jvm.hotspot.gc_interface.GCCause conformance: hierarchy and declared members via reflection.
 * @run main GCCauseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GCCauseTest {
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
        Class<?> c = load("sun.jvm.hotspot.gc_interface.GCCause");
        check(c.getName().equals("sun.jvm.hotspot.gc_interface.GCCause"), "binary name");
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
        check(fs.contains("_adaptive_size_policy"), "declares field _adaptive_size_policy");
        check(fs.contains("_allocation_failure"), "declares field _allocation_failure");
        check(fs.contains("_allocation_profiler"), "declares field _allocation_profiler");
        check(fs.contains("_cms_concurrent_mark"), "declares field _cms_concurrent_mark");
        check(fs.contains("_cms_final_remark"), "declares field _cms_final_remark");
        check(fs.contains("_cms_generation_full"), "declares field _cms_generation_full");
        check(fs.contains("_cms_initial_mark"), "declares field _cms_initial_mark");
        check(fs.contains("_full_gc_alot"), "declares field _full_gc_alot");
        check(fs.contains("_g1_humongous_allocation"), "declares field _g1_humongous_allocation");
        check(fs.contains("_g1_inc_collection_pause"), "declares field _g1_inc_collection_pause");
        check(fs.contains("_gc_locker"), "declares field _gc_locker");
        check(fs.contains("_heap_dump"), "declares field _heap_dump");
        check(fs.contains("_heap_inspection"), "declares field _heap_inspection");
        check(fs.contains("_java_lang_system_gc"), "declares field _java_lang_system_gc");
        check(fs.contains("_jvmti_force_gc"), "declares field _jvmti_force_gc");
        check(fs.contains("_last_ditch_collection"), "declares field _last_ditch_collection");
        check(fs.contains("_last_gc_cause"), "declares field _last_gc_cause");
        check(fs.contains("_metadata_GC_threshold"), "declares field _metadata_GC_threshold");
        check(fs.contains("_no_cause_specified"), "declares field _no_cause_specified");
        check(fs.contains("_no_gc"), "declares field _no_gc");
        check(fs.contains("_old_generation_expanded_on_last_scavenge"), "declares field _old_generation_expanded_on_last_scavenge");
        check(fs.contains("_old_generation_too_full_to_scavenge"), "declares field _old_generation_too_full_to_scavenge");
        check(fs.contains("_scavenge_alot"), "declares field _scavenge_alot");
        check(fs.contains("_tenured_generation_full"), "declares field _tenured_generation_full");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
