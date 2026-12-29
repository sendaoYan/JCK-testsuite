/*
 * @test
 * @summary sun.rmi.rmic.iiop.ContextStack conformance: hierarchy and declared members via reflection.
 * @run main ContextStackTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ContextStackTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.ContextStack");
        check(c.getName().equals("sun.rmi.rmic.iiop.ContextStack"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("anyErrors"), "declares anyErrors");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("dumpCallStack"), "declares dumpCallStack");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getContextCodeString"), "declares getContextCodeString");
        check(ms.contains("getCurrentContextCode"), "declares getCurrentContextCode");
        check(ms.contains("getEnv"), "declares getEnv");
        check(ms.contains("getParentContext"), "declares getParentContext");
        check(ms.contains("isParentAValue"), "declares isParentAValue");
        check(ms.contains("isTraceOn"), "declares isTraceOn");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("push"), "declares push");
        check(ms.contains("setNewContextCode"), "declares setNewContextCode");
        check(ms.contains("setTrace"), "declares setTrace");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toResultString"), "declares toResultString");
        check(ms.contains("toTrialString"), "declares toTrialString");
        check(ms.contains("trace"), "declares trace");
        check(ms.contains("traceCallStack"), "declares traceCallStack");
        check(ms.contains("traceExistingType"), "declares traceExistingType");
        check(ms.contains("tracePrint"), "declares tracePrint");
        check(ms.contains("traceln"), "declares traceln");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CODE_NAMES"), "declares field CODE_NAMES");
        check(fs.contains("EXTENDS"), "declares field EXTENDS");
        check(fs.contains("IMPLEMENTS"), "declares field IMPLEMENTS");
        check(fs.contains("MEMBER"), "declares field MEMBER");
        check(fs.contains("MEMBER_CONSTANT"), "declares field MEMBER_CONSTANT");
        check(fs.contains("MEMBER_STATIC"), "declares field MEMBER_STATIC");
        check(fs.contains("MEMBER_TRANSIENT"), "declares field MEMBER_TRANSIENT");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("METHOD_ARGUMENT"), "declares field METHOD_ARGUMENT");
        check(fs.contains("METHOD_EXCEPTION"), "declares field METHOD_EXCEPTION");
        check(fs.contains("METHOD_RETURN"), "declares field METHOD_RETURN");
        check(fs.contains("TOP"), "declares field TOP");
        check(fs.contains("TRACE_INDENT"), "declares field TRACE_INDENT");
        check(fs.contains("currentIndex"), "declares field currentIndex");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("maxIndex"), "declares field maxIndex");
        check(fs.contains("newCode"), "declares field newCode");
        check(fs.contains("stack"), "declares field stack");
        check(fs.contains("tempContext"), "declares field tempContext");
        check(fs.contains("trace"), "declares field trace");
        check(hasCtor(c, "sun.rmi.rmic.iiop.BatchEnvironment"), "declares ctor(sun.rmi.rmic.iiop.BatchEnvironment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
