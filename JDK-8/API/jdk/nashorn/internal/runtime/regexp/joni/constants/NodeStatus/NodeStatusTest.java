/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.constants.NodeStatus conformance: hierarchy and declared members via reflection.
 * @run main NodeStatusTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeStatusTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeStatus");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeStatus"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NST_ADDR_FIXED"), "declares field NST_ADDR_FIXED");
        check(fs.contains("NST_BY_NUMBER"), "declares field NST_BY_NUMBER");
        check(fs.contains("NST_CALLED"), "declares field NST_CALLED");
        check(fs.contains("NST_CLEN_FIXED"), "declares field NST_CLEN_FIXED");
        check(fs.contains("NST_IN_REPEAT"), "declares field NST_IN_REPEAT");
        check(fs.contains("NST_MARK1"), "declares field NST_MARK1");
        check(fs.contains("NST_MARK2"), "declares field NST_MARK2");
        check(fs.contains("NST_MAX_FIXED"), "declares field NST_MAX_FIXED");
        check(fs.contains("NST_MEM_BACKREFED"), "declares field NST_MEM_BACKREFED");
        check(fs.contains("NST_MIN_FIXED"), "declares field NST_MIN_FIXED");
        check(fs.contains("NST_NAMED_GROUP"), "declares field NST_NAMED_GROUP");
        check(fs.contains("NST_NAME_REF"), "declares field NST_NAME_REF");
        check(fs.contains("NST_NEST_LEVEL"), "declares field NST_NEST_LEVEL");
        check(fs.contains("NST_RECURSION"), "declares field NST_RECURSION");
        check(fs.contains("NST_STOP_BT_SIMPLE_REPEAT"), "declares field NST_STOP_BT_SIMPLE_REPEAT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
