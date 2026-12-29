/*
 * @test
 * @summary com.sun.tools.corba.se.idl.MethodEntry conformance: hierarchy and declared members via reflection.
 * @run main MethodEntryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MethodEntryTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.MethodEntry");
        check(c.getName().equals("com.sun.tools.corba.se.idl.MethodEntry"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.corba.se.idl.SymtabEntry"), "superclass com.sun.tools.corba.se.idl.SymtabEntry");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addContext"), "declares addContext");
        check(ms.contains("addException"), "declares addException");
        check(ms.contains("addExceptionName"), "declares addExceptionName");
        check(ms.contains("addParameter"), "declares addParameter");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("contexts"), "declares contexts");
        check(ms.contains("exceptionNames"), "declares exceptionNames");
        check(ms.contains("exceptions"), "declares exceptions");
        check(ms.contains("exceptionsAddElement"), "declares exceptionsAddElement");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("generator"), "declares generator");
        check(ms.contains("oneway"), "declares oneway");
        check(ms.contains("parameters"), "declares parameters");
        check(ms.contains("type"), "declares type");
        check(ms.contains("valueMethod"), "declares valueMethod");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_contexts"), "declares field _contexts");
        check(fs.contains("_exceptionNames"), "declares field _exceptionNames");
        check(fs.contains("_exceptions"), "declares field _exceptions");
        check(fs.contains("_oneway"), "declares field _oneway");
        check(fs.contains("_parameters"), "declares field _parameters");
        check(fs.contains("_valueMethod"), "declares field _valueMethod");
        check(fs.contains("methodGen"), "declares field methodGen");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.InterfaceEntry", "com.sun.tools.corba.se.idl.IDLID"), "declares ctor(com.sun.tools.corba.se.idl.InterfaceEntry,com.sun.tools.corba.se.idl.IDLID)");
        check(hasCtor(c, "com.sun.tools.corba.se.idl.MethodEntry"), "declares ctor(com.sun.tools.corba.se.idl.MethodEntry)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
