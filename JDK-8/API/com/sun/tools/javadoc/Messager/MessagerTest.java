/*
 * @test
 * @summary com.sun.tools.javadoc.Messager conformance: hierarchy and declared members via reflection.
 * @run main MessagerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MessagerTest {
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
        Class<?> c = load("com.sun.tools.javadoc.Messager");
        check(c.getName().equals("com.sun.tools.javadoc.Messager"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.util.Log"), "superclass com.sun.tools.javac.util.Log");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.DocErrorReporter"), "implements com.sun.javadoc.DocErrorReporter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("error"), "declares error");
        check(ms.contains("exit"), "declares exit");
        check(ms.contains("exitNotice"), "declares exitNotice");
        check(ms.contains("getText"), "declares getText");
        check(ms.contains("instance0"), "declares instance0");
        check(ms.contains("nerrors"), "declares nerrors");
        check(ms.contains("notice"), "declares notice");
        check(ms.contains("nwarnings"), "declares nwarnings");
        check(ms.contains("preRegister"), "declares preRegister");
        check(ms.contains("printError"), "declares printError");
        check(ms.contains("printNotice"), "declares printNotice");
        check(ms.contains("printWarning"), "declares printWarning");
        check(ms.contains("report"), "declares report");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NOPOS"), "declares field NOPOS");
        check(fs.contains("defaultErrWriter"), "declares field defaultErrWriter");
        check(fs.contains("defaultNoticeWriter"), "declares field defaultNoticeWriter");
        check(fs.contains("defaultWarnWriter"), "declares field defaultWarnWriter");
        check(fs.contains("javadocDiags"), "declares field javadocDiags");
        check(fs.contains("locale"), "declares field locale");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("programName"), "declares field programName");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "java.lang.String"), "declares ctor(com.sun.tools.javac.util.Context,java.lang.String)");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "java.lang.String", "java.io.PrintWriter", "java.io.PrintWriter", "java.io.PrintWriter"), "declares ctor(com.sun.tools.javac.util.Context,java.lang.String,java.io.PrintWriter,java.io.PrintWriter,java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
