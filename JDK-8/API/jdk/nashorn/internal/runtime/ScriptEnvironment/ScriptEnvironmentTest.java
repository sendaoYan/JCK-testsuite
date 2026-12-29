/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ScriptEnvironment conformance: hierarchy and declared members via reflection.
 * @run main ScriptEnvironmentTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptEnvironmentTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ScriptEnvironment");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ScriptEnvironment"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getErr"), "declares getErr");
        check(ms.contains("getFiles"), "declares getFiles");
        check(ms.contains("getNamespace"), "declares getNamespace");
        check(ms.contains("getOut"), "declares getOut");
        check(ms.contains("hasLogger"), "declares hasLogger");
        check(ms.contains("isTimingEnabled"), "declares isTimingEnabled");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALLOW_EAGER_COMPILATION_SILENT_OVERRIDE"), "declares field ALLOW_EAGER_COMPILATION_SILENT_OVERRIDE");
        check(fs.contains("COMPILE_ONLY_OPTIMISTIC_ARG"), "declares field COMPILE_ONLY_OPTIMISTIC_ARG");
        check(fs.contains("_callsite_flags"), "declares field _callsite_flags");
        check(fs.contains("_class_cache_size"), "declares field _class_cache_size");
        check(fs.contains("_compile_only"), "declares field _compile_only");
        check(fs.contains("_const_as_var"), "declares field _const_as_var");
        check(fs.contains("_debug_lines"), "declares field _debug_lines");
        check(fs.contains("_dest_dir"), "declares field _dest_dir");
        check(fs.contains("_dump_on_error"), "declares field _dump_on_error");
        check(fs.contains("_early_lvalue_error"), "declares field _early_lvalue_error");
        check(fs.contains("_empty_statements"), "declares field _empty_statements");
        check(fs.contains("_es6"), "declares field _es6");
        check(fs.contains("_fullversion"), "declares field _fullversion");
        check(fs.contains("_function_statement"), "declares field _function_statement");
        check(fs.contains("_fx"), "declares field _fx");
        check(fs.contains("_global_per_engine"), "declares field _global_per_engine");
        check(fs.contains("_lazy_compilation"), "declares field _lazy_compilation");
        check(fs.contains("_loader_per_compile"), "declares field _loader_per_compile");
        check(fs.contains("_locale"), "declares field _locale");
        check(fs.contains("_loggers"), "declares field _loggers");
        check(fs.contains("_no_java"), "declares field _no_java");
        check(fs.contains("_no_syntax_extensions"), "declares field _no_syntax_extensions");
        check(fs.contains("_no_typed_arrays"), "declares field _no_typed_arrays");
        check(fs.contains("_optimistic_types"), "declares field _optimistic_types");
        check(fs.contains("_parse_only"), "declares field _parse_only");
        check(fs.contains("_persistent_cache"), "declares field _persistent_cache");
        check(fs.contains("_print_ast"), "declares field _print_ast");
        check(fs.contains("_print_code"), "declares field _print_code");
        check(fs.contains("_print_code_dir"), "declares field _print_code_dir");
        check(fs.contains("_print_code_func"), "declares field _print_code_func");
        check(fs.contains("_print_lower_ast"), "declares field _print_lower_ast");
        check(fs.contains("_print_lower_parse"), "declares field _print_lower_parse");
        check(fs.contains("_print_mem_usage"), "declares field _print_mem_usage");
        check(fs.contains("_print_no_newline"), "declares field _print_no_newline");
        check(fs.contains("_print_parse"), "declares field _print_parse");
        check(fs.contains("_print_symbols"), "declares field _print_symbols");
        check(fs.contains("_scripting"), "declares field _scripting");
        check(fs.contains("_strict"), "declares field _strict");
        check(fs.contains("_timezone"), "declares field _timezone");
        check(fs.contains("_timing"), "declares field _timing");
        check(fs.contains("_verify_code"), "declares field _verify_code");
        check(fs.contains("_version"), "declares field _version");
        check(fs.contains("err"), "declares field err");
        check(fs.contains("namespace"), "declares field namespace");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("out"), "declares field out");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.options.Options", "java.io.PrintWriter", "java.io.PrintWriter"), "declares ctor(jdk.nashorn.internal.runtime.options.Options,java.io.PrintWriter,java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
