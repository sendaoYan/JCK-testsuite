/*
 * @test
 * @summary com.sun.tools.corba.se.idl.Util conformance: hierarchy and declared members via reflection.
 * @run main UtilTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UtilTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.Util");
        check(c.getName().equals("com.sun.tools.corba.se.idl.Util"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("absDelta"), "declares absDelta");
        check(ms.contains("capitalize"), "declares capitalize");
        check(ms.contains("getAbsolutePath"), "declares getAbsolutePath");
        check(ms.contains("getDefaultMessage"), "declares getDefaultMessage");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getVersion"), "declares getVersion");
        check(ms.contains("isAttribute"), "declares isAttribute");
        check(ms.contains("isConst"), "declares isConst");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isException"), "declares isException");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isMethod"), "declares isMethod");
        check(ms.contains("isModule"), "declares isModule");
        check(ms.contains("isParameter"), "declares isParameter");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("isSequence"), "declares isSequence");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("isStruct"), "declares isStruct");
        check(ms.contains("isTypedef"), "declares isTypedef");
        check(ms.contains("isUnion"), "declares isUnion");
        check(ms.contains("readMessages"), "declares readMessages");
        check(ms.contains("registerMessageFile"), "declares registerMessageFile");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("defaultKey"), "declares field defaultKey");
        check(fs.contains("emptyID"), "declares field emptyID");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("msgFiles"), "declares field msgFiles");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
