/*
 * @test
 * @summary sun.jvm.hotspot.CommandProcessor conformance: hierarchy and declared members via reflection.
 * @run main CommandProcessorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CommandProcessorTest {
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
        Class<?> c = load("sun.jvm.hotspot.CommandProcessor");
        check(c.getName().equals("sun.jvm.hotspot.CommandProcessor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("dumpFields"), "declares dumpFields");
        check(ms.contains("dumpType"), "declares dumpType");
        check(ms.contains("executeCommand"), "declares executeCommand");
        check(ms.contains("findCommand"), "declares findCommand");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("parseAddress"), "declares parseAddress");
        check(ms.contains("postAttach"), "declares postAttach");
        check(ms.contains("preAttach"), "declares preAttach");
        check(ms.contains("printPrompt"), "declares printPrompt");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("registerCommand"), "declares registerCommand");
        check(ms.contains("run"), "declares run");
        check(ms.contains("setErr"), "declares setErr");
        check(ms.contains("setOutput"), "declares setOutput");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("agent"), "declares field agent");
        check(fs.contains("commandList"), "declares field commandList");
        check(fs.contains("commands"), "declares field commands");
        check(fs.contains("debugger"), "declares field debugger");
        check(fs.contains("doEcho"), "declares field doEcho");
        check(fs.contains("err"), "declares field err");
        check(fs.contains("history"), "declares field history");
        check(fs.contains("historyPattern"), "declares field historyPattern");
        check(fs.contains("in"), "declares field in");
        check(fs.contains("jsengine"), "declares field jsengine");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("quit"), "declares field quit");
        check(fs.contains("verboseExceptions"), "declares field verboseExceptions");
        check(hasCtor(c, "sun.jvm.hotspot.CommandProcessor$DebuggerInterface", "java.io.BufferedReader", "java.io.PrintStream", "java.io.PrintStream"), "declares ctor(sun.jvm.hotspot.CommandProcessor$DebuggerInterface,java.io.BufferedReader,java.io.PrintStream,java.io.PrintStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
