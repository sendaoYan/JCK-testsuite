/*
 * @test
 * @summary jdk.nashorn.api.scripting.NashornScriptEngineFactory conformance: hierarchy and declared members via reflection.
 * @run main NashornScriptEngineFactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornScriptEngineFactoryTest {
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
        Class<?> c = load("jdk.nashorn.api.scripting.NashornScriptEngineFactory");
        check(c.getName().equals("jdk.nashorn.api.scripting.NashornScriptEngineFactory"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.script.ScriptEngineFactory"), "implements javax.script.ScriptEngineFactory");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkConfigPermission"), "declares checkConfigPermission");
        check(ms.contains("getAppClassLoader"), "declares getAppClassLoader");
        check(ms.contains("getEngineName"), "declares getEngineName");
        check(ms.contains("getEngineVersion"), "declares getEngineVersion");
        check(ms.contains("getExtensions"), "declares getExtensions");
        check(ms.contains("getLanguageName"), "declares getLanguageName");
        check(ms.contains("getLanguageVersion"), "declares getLanguageVersion");
        check(ms.contains("getMethodCallSyntax"), "declares getMethodCallSyntax");
        check(ms.contains("getMimeTypes"), "declares getMimeTypes");
        check(ms.contains("getNames"), "declares getNames");
        check(ms.contains("getOutputStatement"), "declares getOutputStatement");
        check(ms.contains("getParameter"), "declares getParameter");
        check(ms.contains("getProgram"), "declares getProgram");
        check(ms.contains("getScriptEngine"), "declares getScriptEngine");
        check(ms.contains("immutableList"), "declares immutableList");
        check(ms.contains("newEngine"), "declares newEngine");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_OPTIONS"), "declares field DEFAULT_OPTIONS");
        check(fs.contains("extensions"), "declares field extensions");
        check(fs.contains("mimeTypes"), "declares field mimeTypes");
        check(fs.contains("names"), "declares field names");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
