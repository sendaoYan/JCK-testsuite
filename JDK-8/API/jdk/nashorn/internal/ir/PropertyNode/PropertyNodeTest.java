/*
 * @test
 * @summary jdk.nashorn.internal.ir.PropertyNode conformance: hierarchy and declared members via reflection.
 * @run main PropertyNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PropertyNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.PropertyNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.PropertyNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Node"), "superclass jdk.nashorn.internal.ir.Node");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getKey"), "declares getKey");
        check(ms.contains("getKeyName"), "declares getKeyName");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("setGetter"), "declares setGetter");
        check(ms.contains("setKey"), "declares setKey");
        check(ms.contains("setSetter"), "declares setSetter");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("getter"), "declares field getter");
        check(fs.contains("key"), "declares field key");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("setter"), "declares field setter");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "jdk.nashorn.internal.ir.PropertyNode", "jdk.nashorn.internal.ir.PropertyKey", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.FunctionNode", "jdk.nashorn.internal.ir.FunctionNode"), "declares ctor(jdk.nashorn.internal.ir.PropertyNode,jdk.nashorn.internal.ir.PropertyKey,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.FunctionNode,jdk.nashorn.internal.ir.FunctionNode)");
        check(hasCtor(c, "long", "int", "jdk.nashorn.internal.ir.PropertyKey", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.FunctionNode", "jdk.nashorn.internal.ir.FunctionNode"), "declares ctor(long,int,jdk.nashorn.internal.ir.PropertyKey,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.FunctionNode,jdk.nashorn.internal.ir.FunctionNode)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
