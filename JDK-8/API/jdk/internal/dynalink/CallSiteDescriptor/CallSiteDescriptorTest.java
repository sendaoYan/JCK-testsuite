/*
 * @test
 * @summary jdk.internal.dynalink.CallSiteDescriptor conformance: hierarchy and declared members via reflection.
 * @run main CallSiteDescriptorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CallSiteDescriptorTest {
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
        Class<?> c = load("jdk.internal.dynalink.CallSiteDescriptor");
        check(c.getName().equals("jdk.internal.dynalink.CallSiteDescriptor"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("changeMethodType"), "declares changeMethodType");
        check(ms.contains("getLookup"), "declares getLookup");
        check(ms.contains("getMethodType"), "declares getMethodType");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameToken"), "declares getNameToken");
        check(ms.contains("getNameTokenCount"), "declares getNameTokenCount");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME_OPERAND"), "declares field NAME_OPERAND");
        check(fs.contains("OPERATOR"), "declares field OPERATOR");
        check(fs.contains("OPERATOR_DELIMITER"), "declares field OPERATOR_DELIMITER");
        check(fs.contains("SCHEME"), "declares field SCHEME");
        check(fs.contains("TOKEN_DELIMITER"), "declares field TOKEN_DELIMITER");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
