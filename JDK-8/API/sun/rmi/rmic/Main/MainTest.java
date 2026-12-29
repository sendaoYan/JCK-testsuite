/*
 * @test
 * @summary sun.rmi.rmic.Main conformance: hierarchy and declared members via reflection.
 * @run main MainTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MainTest {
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
        Class<?> c = load("sun.rmi.rmic.Main");
        check(c.getName().equals("sun.rmi.rmic.Main"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Constants"), "implements sun.rmi.rmic.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addGenerator"), "declares addGenerator");
        check(ms.contains("checkGeneratorArg"), "declares checkGeneratorArg");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("compileAllClasses"), "declares compileAllClasses");
        check(ms.contains("compileClass"), "declares compileClass");
        check(ms.contains("doCompile"), "declares doCompile");
        check(ms.contains("error"), "declares error");
        check(ms.contains("getArray"), "declares getArray");
        check(ms.contains("getDestinationDir"), "declares getDestinationDir");
        check(ms.contains("getEnv"), "declares getEnv");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("initResources"), "declares initResources");
        check(ms.contains("main"), "declares main");
        check(ms.contains("output"), "declares output");
        check(ms.contains("parseArgs"), "declares parseArgs");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classPathString"), "declares field classPathString");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("destDir"), "declares field destDir");
        check(fs.contains("environmentClass"), "declares field environmentClass");
        check(fs.contains("extDirsArg"), "declares field extDirsArg");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("generatorArgs"), "declares field generatorArgs");
        check(fs.contains("generators"), "declares field generators");
        check(fs.contains("iiopGeneration"), "declares field iiopGeneration");
        check(fs.contains("keepGenerated"), "declares field keepGenerated");
        check(fs.contains("nocompile"), "declares field nocompile");
        check(fs.contains("nowrite"), "declares field nowrite");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("program"), "declares field program");
        check(fs.contains("resources"), "declares field resources");
        check(fs.contains("resourcesExt"), "declares field resourcesExt");
        check(fs.contains("resourcesInitialized"), "declares field resourcesInitialized");
        check(fs.contains("sourcePathArg"), "declares field sourcePathArg");
        check(fs.contains("status"), "declares field status");
        check(fs.contains("sysClassPathArg"), "declares field sysClassPathArg");
        check(fs.contains("tm"), "declares field tm");
        check(hasCtor(c, "java.io.OutputStream", "java.lang.String"), "declares ctor(java.io.OutputStream,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
