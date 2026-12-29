/*
 * @test
 * @summary jdk.nashorn.api.scripting.NashornScriptEngine conformance: hierarchy and declared members via reflection.
 * @run main NashornScriptEngineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornScriptEngineTest {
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
        Class<?> c = load("jdk.nashorn.api.scripting.NashornScriptEngine");
        check(c.getName().equals("jdk.nashorn.api.scripting.NashornScriptEngine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.script.AbstractScriptEngine"), "superclass javax.script.AbstractScriptEngine");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.script.Compilable"), "implements javax.script.Compilable");
        check(in.contains("javax.script.Invocable"), "implements javax.script.Invocable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asCompiledScript"), "declares asCompiledScript");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("compileImpl"), "declares compileImpl");
        check(ms.contains("createBindings"), "declares createBindings");
        check(ms.contains("createGlobalMirror"), "declares createGlobalMirror");
        check(ms.contains("createNashornGlobal"), "declares createNashornGlobal");
        check(ms.contains("createPermAccCtxt"), "declares createPermAccCtxt");
        check(ms.contains("eval"), "declares eval");
        check(ms.contains("evalImpl"), "declares evalImpl");
        check(ms.contains("getFactory"), "declares getFactory");
        check(ms.contains("getInterface"), "declares getInterface");
        check(ms.contains("getInterfaceInner"), "declares getInterfaceInner");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getNashornGlobalFrom"), "declares getNashornGlobalFrom");
        check(ms.contains("getScriptName"), "declares getScriptName");
        check(ms.contains("globalFromMirror"), "declares globalFromMirror");
        check(ms.contains("invokeFunction"), "declares invokeFunction");
        check(ms.contains("invokeImpl"), "declares invokeImpl");
        check(ms.contains("invokeMethod"), "declares invokeMethod");
        check(ms.contains("isInterfaceImplemented"), "declares isInterfaceImplemented");
        check(ms.contains("isOfContext"), "declares isOfContext");
        check(ms.contains("makeSource"), "declares makeSource");
        check(ms.contains("throwAsScriptException"), "declares throwAsScriptException");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CREATE_CONTEXT_ACC_CTXT"), "declares field CREATE_CONTEXT_ACC_CTXT");
        check(fs.contains("CREATE_GLOBAL_ACC_CTXT"), "declares field CREATE_GLOBAL_ACC_CTXT");
        check(fs.contains("MESSAGES_BUNDLE"), "declares field MESSAGES_BUNDLE");
        check(fs.contains("MESSAGES_RESOURCE"), "declares field MESSAGES_RESOURCE");
        check(fs.contains("NASHORN_GLOBAL"), "declares field NASHORN_GLOBAL");
        check(fs.contains("_global_per_engine"), "declares field _global_per_engine");
        check(fs.contains("factory"), "declares field factory");
        check(fs.contains("global"), "declares field global");
        check(fs.contains("nashornContext"), "declares field nashornContext");
        check(hasCtor(c, "jdk.nashorn.api.scripting.NashornScriptEngineFactory", "[Ljava.lang.String;", "java.lang.ClassLoader", "jdk.nashorn.api.scripting.ClassFilter"), "declares ctor(jdk.nashorn.api.scripting.NashornScriptEngineFactory,[Ljava.lang.String;,java.lang.ClassLoader,jdk.nashorn.api.scripting.ClassFilter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
