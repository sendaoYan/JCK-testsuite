/*
 * @test
 * @summary jdk.nashorn.internal.codegen.CompileUnit conformance: hierarchy and declared members via reflection.
 * @run main CompileUnitTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompileUnitTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.CompileUnit");
        check(c.getName().equals("jdk.nashorn.internal.codegen.CompileUnit"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFunctionInitializer"), "declares addFunctionInitializer");
        check(ms.contains("addWeight"), "declares addWeight");
        check(ms.contains("canHold"), "declares canHold");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("createCompileUnitSet"), "declares createCompileUnitSet");
        check(ms.contains("getClassEmitter"), "declares getClassEmitter");
        check(ms.contains("getCode"), "declares getCode");
        check(ms.contains("getEmittedUnitCount"), "declares getEmittedUnitCount");
        check(ms.contains("getFunctionNodes"), "declares getFunctionNodes");
        check(ms.contains("getUnitClassName"), "declares getUnitClassName");
        check(ms.contains("hasCode"), "declares hasCode");
        check(ms.contains("increaseEmitCount"), "declares increaseEmitCount");
        check(ms.contains("initializeFunctionsCode"), "declares initializeFunctionsCode");
        check(ms.contains("isInitializing"), "declares isInitializing");
        check(ms.contains("isUsed"), "declares isUsed");
        check(ms.contains("setCode"), "declares setCode");
        check(ms.contains("setUsed"), "declares setUsed");
        check(ms.contains("shortName"), "declares shortName");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classEmitter"), "declares field classEmitter");
        check(fs.contains("className"), "declares field className");
        check(fs.contains("clazz"), "declares field clazz");
        check(fs.contains("emittedUnitCount"), "declares field emittedUnitCount");
        check(fs.contains("functions"), "declares field functions");
        check(fs.contains("isUsed"), "declares field isUsed");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("weight"), "declares field weight");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.codegen.ClassEmitter", "long"), "declares ctor(java.lang.String,jdk.nashorn.internal.codegen.ClassEmitter,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
