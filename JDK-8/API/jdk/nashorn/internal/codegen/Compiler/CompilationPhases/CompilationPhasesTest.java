/*
 * @test
 * @summary jdk.nashorn.internal.codegen.Compiler.CompilationPhases conformance: hierarchy and declared members via reflection.
 * @run main CompilationPhasesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompilationPhasesTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.Compiler$CompilationPhases");
        check(c.getName().equals("jdk.nashorn.internal.codegen.Compiler$CompilationPhases"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.lang.Iterable"), "implements java.lang.Iterable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("concat"), "declares concat");
        check(ms.contains("concatPhases"), "declares concatPhases");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("getDesc"), "declares getDesc");
        check(ms.contains("isRestOfCompilation"), "declares isRestOfCompilation");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMPILE_ALL"), "declares field COMPILE_ALL");
        check(fs.contains("COMPILE_ALL_CACHED"), "declares field COMPILE_ALL_CACHED");
        check(fs.contains("COMPILE_ALL_NO_INSTALL"), "declares field COMPILE_ALL_NO_INSTALL");
        check(fs.contains("COMPILE_ALL_RESTOF"), "declares field COMPILE_ALL_RESTOF");
        check(fs.contains("COMPILE_CACHED_RESTOF"), "declares field COMPILE_CACHED_RESTOF");
        check(fs.contains("COMPILE_CACHED_UPTO_BYTECODE"), "declares field COMPILE_CACHED_UPTO_BYTECODE");
        check(fs.contains("COMPILE_UPTO_BYTECODE"), "declares field COMPILE_UPTO_BYTECODE");
        check(fs.contains("COMPILE_UPTO_CACHED"), "declares field COMPILE_UPTO_CACHED");
        check(fs.contains("GENERATE_BYTECODE_AND_INSTALL"), "declares field GENERATE_BYTECODE_AND_INSTALL");
        check(fs.contains("GENERATE_BYTECODE_AND_INSTALL_RESTOF"), "declares field GENERATE_BYTECODE_AND_INSTALL_RESTOF");
        check(fs.contains("RECOMPILE_CACHED_UPTO_BYTECODE"), "declares field RECOMPILE_CACHED_UPTO_BYTECODE");
        check(fs.contains("desc"), "declares field desc");
        check(fs.contains("phases"), "declares field phases");
        check(hasCtor(c, "java.lang.String", "[Ljdk.nashorn.internal.codegen.CompilationPhase;"), "declares ctor(java.lang.String,[Ljdk.nashorn.internal.codegen.CompilationPhase;)");
        check(hasCtor(c, "java.lang.String", "[Ljdk.nashorn.internal.codegen.Compiler$CompilationPhases;"), "declares ctor(java.lang.String,[Ljdk.nashorn.internal.codegen.Compiler$CompilationPhases;)");
        check(hasCtor(c, "java.lang.String", "java.util.List"), "declares ctor(java.lang.String,java.util.List)");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.codegen.CompilationPhase", "jdk.nashorn.internal.codegen.Compiler$CompilationPhases"), "declares ctor(java.lang.String,jdk.nashorn.internal.codegen.CompilationPhase,jdk.nashorn.internal.codegen.Compiler$CompilationPhases)");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.codegen.Compiler$CompilationPhases"), "declares ctor(java.lang.String,jdk.nashorn.internal.codegen.Compiler$CompilationPhases)");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.codegen.Compiler$CompilationPhases", "[Ljdk.nashorn.internal.codegen.CompilationPhase;"), "declares ctor(java.lang.String,jdk.nashorn.internal.codegen.Compiler$CompilationPhases,[Ljdk.nashorn.internal.codegen.CompilationPhase;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
