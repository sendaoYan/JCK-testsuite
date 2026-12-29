/*
 * @test
 * @summary jdk.nashorn.internal.ir.RuntimeNode conformance: hierarchy and declared members via reflection.
 * @run main RuntimeNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RuntimeNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.RuntimeNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.RuntimeNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getArgs"), "declares getArgs");
        check(ms.contains("getRequest"), "declares getRequest");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isPrimitive"), "declares isPrimitive");
        check(ms.contains("setArgs"), "declares setArgs");
        check(ms.contains("setRequest"), "declares setRequest");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("args"), "declares field args");
        check(fs.contains("request"), "declares field request");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "jdk.nashorn.internal.ir.BinaryNode"), "declares ctor(jdk.nashorn.internal.ir.BinaryNode)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.RuntimeNode$Request", "[Ljdk.nashorn.internal.ir.Expression;"), "declares ctor(jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.RuntimeNode$Request,[Ljdk.nashorn.internal.ir.Expression;)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.RuntimeNode$Request", "java.util.List"), "declares ctor(jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.RuntimeNode$Request,java.util.List)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.RuntimeNode", "jdk.nashorn.internal.ir.RuntimeNode$Request", "java.util.List"), "declares ctor(jdk.nashorn.internal.ir.RuntimeNode,jdk.nashorn.internal.ir.RuntimeNode$Request,java.util.List)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.UnaryNode", "jdk.nashorn.internal.ir.RuntimeNode$Request"), "declares ctor(jdk.nashorn.internal.ir.UnaryNode,jdk.nashorn.internal.ir.RuntimeNode$Request)");
        check(hasCtor(c, "long", "int", "jdk.nashorn.internal.ir.RuntimeNode$Request", "[Ljdk.nashorn.internal.ir.Expression;"), "declares ctor(long,int,jdk.nashorn.internal.ir.RuntimeNode$Request,[Ljdk.nashorn.internal.ir.Expression;)");
        check(hasCtor(c, "long", "int", "jdk.nashorn.internal.ir.RuntimeNode$Request", "java.util.List"), "declares ctor(long,int,jdk.nashorn.internal.ir.RuntimeNode$Request,java.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
