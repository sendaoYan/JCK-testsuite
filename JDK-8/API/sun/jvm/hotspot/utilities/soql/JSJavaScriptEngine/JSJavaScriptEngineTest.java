/*
 * @test
 * @summary sun.jvm.hotspot.utilities.soql.JSJavaScriptEngine conformance: hierarchy and declared members via reflection.
 * @run main JSJavaScriptEngineTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSJavaScriptEngineTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.soql.JSJavaScriptEngine");
        check(c.getName().equals("sun.jvm.hotspot.utilities.soql.JSJavaScriptEngine"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.soql.MapScriptObject"), "superclass sun.jvm.hotspot.utilities.soql.MapScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("address"), "declares address");
        check(ms.contains("call"), "declares call");
        check(ms.contains("classof"), "declares classof");
        check(ms.contains("defineFunction"), "declares defineFunction");
        check(ms.contains("dumpClass"), "declares dumpClass");
        check(ms.contains("dumpHeap"), "declares dumpHeap");
        check(ms.contains("evalReader"), "declares evalReader");
        check(ms.contains("evalString"), "declares evalString");
        check(ms.contains("getErrorStream"), "declares getErrorStream");
        check(ms.contains("getInputReader"), "declares getInputReader");
        check(ms.contains("getJSJavaFactory"), "declares getJSJavaFactory");
        check(ms.contains("getObjectReader"), "declares getObjectReader");
        check(ms.contains("getOutputStream"), "declares getOutputStream");
        check(ms.contains("getOwningThread"), "declares getOwningThread");
        check(ms.contains("getScriptEngine"), "declares getScriptEngine");
        check(ms.contains("getUserInitFileDir"), "declares getUserInitFileDir");
        check(ms.contains("getUserInitFileName"), "declares getUserInitFileName");
        check(ms.contains("help"), "declares help");
        check(ms.contains("identityHash"), "declares identityHash");
        check(ms.contains("isQuitting"), "declares isQuitting");
        check(ms.contains("load"), "declares load");
        check(ms.contains("loadInitFile"), "declares loadInitFile");
        check(ms.contains("loadUserInitFile"), "declares loadUserInitFile");
        check(ms.contains("mirror"), "declares mirror");
        check(ms.contains("object"), "declares object");
        check(ms.contains("owner"), "declares owner");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printError"), "declares printError");
        check(ms.contains("printPrompt"), "declares printPrompt");
        check(ms.contains("println"), "declares println");
        check(ms.contains("processSource"), "declares processSource");
        check(ms.contains("quit"), "declares quit");
        check(ms.contains("read"), "declares read");
        check(ms.contains("sizeof"), "declares sizeof");
        check(ms.contains("start"), "declares start");
        check(ms.contains("startConsole"), "declares startConsole");
        check(ms.contains("staticof"), "declares staticof");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeln"), "declares writeln");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("debug"), "declares field debug");
        check(fs.contains("engine"), "declares field engine");
        check(fs.contains("inReader"), "declares field inReader");
        check(fs.contains("quitting"), "declares field quitting");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "boolean"), "declares ctor(boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
