/*
 * @test
 * @summary com.sun.tools.script.shell.Main conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.tools.script.shell.Main");
        check(c.getName().equals("com.sun.tools.script.shell.Main"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFileSource"), "declares addFileSource");
        check(ms.contains("addInteractiveMode"), "declares addInteractiveMode");
        check(ms.contains("addStringSource"), "declares addStringSource");
        check(ms.contains("checkClassPath"), "declares checkClassPath");
        check(ms.contains("evaluateReader"), "declares evaluateReader");
        check(ms.contains("evaluateStream"), "declares evaluateStream");
        check(ms.contains("evaluateString"), "declares evaluateString");
        check(ms.contains("fileToURL"), "declares fileToURL");
        check(ms.contains("getError"), "declares getError");
        check(ms.contains("getIn"), "declares getIn");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getPrompt"), "declares getPrompt");
        check(ms.contains("getScriptEngine"), "declares getScriptEngine");
        check(ms.contains("initScriptEngine"), "declares initScriptEngine");
        check(ms.contains("listScriptEngines"), "declares listScriptEngines");
        check(ms.contains("main"), "declares main");
        check(ms.contains("pathToURLs"), "declares pathToURLs");
        check(ms.contains("processOptions"), "declares processOptions");
        check(ms.contains("processSource"), "declares processSource");
        check(ms.contains("setScriptArguments"), "declares setScriptArguments");
        check(ms.contains("setScriptFilename"), "declares setScriptFilename");
        check(ms.contains("usage"), "declares usage");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BUNDLE_NAME"), "declares field BUNDLE_NAME");
        check(fs.contains("DEFAULT_LANGUAGE"), "declares field DEFAULT_LANGUAGE");
        check(fs.contains("EXIT_CMD_NO_CLASSPATH"), "declares field EXIT_CMD_NO_CLASSPATH");
        check(fs.contains("EXIT_CMD_NO_ENCODING"), "declares field EXIT_CMD_NO_ENCODING");
        check(fs.contains("EXIT_CMD_NO_FILE"), "declares field EXIT_CMD_NO_FILE");
        check(fs.contains("EXIT_CMD_NO_LANG"), "declares field EXIT_CMD_NO_LANG");
        check(fs.contains("EXIT_CMD_NO_PROPNAME"), "declares field EXIT_CMD_NO_PROPNAME");
        check(fs.contains("EXIT_CMD_NO_SCRIPT"), "declares field EXIT_CMD_NO_SCRIPT");
        check(fs.contains("EXIT_ENGINE_NOT_FOUND"), "declares field EXIT_ENGINE_NOT_FOUND");
        check(fs.contains("EXIT_FILE_NOT_FOUND"), "declares field EXIT_FILE_NOT_FOUND");
        check(fs.contains("EXIT_MULTIPLE_STDIN"), "declares field EXIT_MULTIPLE_STDIN");
        check(fs.contains("EXIT_NO_ENCODING_FOUND"), "declares field EXIT_NO_ENCODING_FOUND");
        check(fs.contains("EXIT_SCRIPT_ERROR"), "declares field EXIT_SCRIPT_ERROR");
        check(fs.contains("EXIT_SUCCESS"), "declares field EXIT_SUCCESS");
        check(fs.contains("EXIT_UNKNOWN_OPTION"), "declares field EXIT_UNKNOWN_OPTION");
        check(fs.contains("PROGRAM_NAME"), "declares field PROGRAM_NAME");
        check(fs.contains("engineManager"), "declares field engineManager");
        check(fs.contains("engines"), "declares field engines");
        check(fs.contains("msgRes"), "declares field msgRes");
        check(fs.contains("scripts"), "declares field scripts");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
