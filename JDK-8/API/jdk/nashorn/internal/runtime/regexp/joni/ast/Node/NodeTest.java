/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.Node conformance: hierarchy and declared members via reflection.
 * @run main NodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.Node");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.Node"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.NodeType"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.NodeType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getAddressName"), "declares getAddressName");
        check(ms.contains("getChild"), "declares getChild");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getType2Bit"), "declares getType2Bit");
        check(ms.contains("isAllowedInLookBehind"), "declares isAllowedInLookBehind");
        check(ms.contains("isInvalidQuantifier"), "declares isInvalidQuantifier");
        check(ms.contains("isSimple"), "declares isSimple");
        check(ms.contains("pad"), "declares pad");
        check(ms.contains("setChild"), "declares setChild");
        check(ms.contains("swap"), "declares swap");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("verifyTree"), "declares verifyTree");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("parent"), "declares field parent");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
