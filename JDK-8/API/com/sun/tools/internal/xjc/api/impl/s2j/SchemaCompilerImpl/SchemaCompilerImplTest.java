/*
 * @test
 * @summary com.sun.tools.internal.xjc.api.impl.s2j.SchemaCompilerImpl conformance: hierarchy and declared members via reflection.
 * @run main SchemaCompilerImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaCompilerImplTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.api.impl.s2j.SchemaCompilerImpl");
        check(c.getName().equals("com.sun.tools.internal.xjc.api.impl.s2j.SchemaCompilerImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.ErrorReceiver"), "superclass com.sun.tools.internal.xjc.ErrorReceiver");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.internal.xjc.api.SchemaCompiler"), "implements com.sun.tools.internal.xjc.api.SchemaCompiler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bind"), "declares bind");
        check(ms.contains("checkAbsoluteness"), "declares checkAbsoluteness");
        check(ms.contains("error"), "declares error");
        check(ms.contains("fatalError"), "declares fatalError");
        check(ms.contains("forcePackageName"), "declares forcePackageName");
        check(ms.contains("getOptions"), "declares getOptions");
        check(ms.contains("getParserHandler"), "declares getParserHandler");
        check(ms.contains("info"), "declares info");
        check(ms.contains("parseSchema"), "declares parseSchema");
        check(ms.contains("resetSchema"), "declares resetSchema");
        check(ms.contains("setClassNameAllocator"), "declares setClassNameAllocator");
        check(ms.contains("setDefaultPackageName"), "declares setDefaultPackageName");
        check(ms.contains("setEntityResolver"), "declares setEntityResolver");
        check(ms.contains("setErrorListener"), "declares setErrorListener");
        check(ms.contains("setTargetVersion"), "declares setTargetVersion");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NO_CORRECTNESS_CHECK"), "declares field NO_CORRECTNESS_CHECK");
        check(fs.contains("errorListener"), "declares field errorListener");
        check(fs.contains("forest"), "declares field forest");
        check(fs.contains("hadError"), "declares field hadError");
        check(fs.contains("opts"), "declares field opts");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
