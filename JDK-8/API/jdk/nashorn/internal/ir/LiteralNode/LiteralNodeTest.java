/*
 * @test
 * @summary jdk.nashorn.internal.ir.LiteralNode conformance: hierarchy and declared members via reflection.
 * @run main LiteralNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LiteralNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.LiteralNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.LiteralNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.PropertyKey"), "implements jdk.nashorn.internal.ir.PropertyKey");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("getInt32"), "declares getInt32");
        check(ms.contains("getLong"), "declares getLong");
        check(ms.contains("getNumber"), "declares getNumber");
        check(ms.contains("getObject"), "declares getObject");
        check(ms.contains("getPropertyName"), "declares getPropertyName");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getUint32"), "declares getUint32");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isConstant"), "declares isConstant");
        check(ms.contains("isNull"), "declares isNull");
        check(ms.contains("isNumeric"), "declares isNumeric");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("newInstance"), "declares newInstance");
        check(ms.contains("objectAsConstant"), "declares objectAsConstant");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueToArray"), "declares valueToArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("POSTSET_MARKER"), "declares field POSTSET_MARKER");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "jdk.nashorn.internal.ir.LiteralNode"), "declares ctor(jdk.nashorn.internal.ir.LiteralNode)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.LiteralNode", "java.lang.Object"), "declares ctor(jdk.nashorn.internal.ir.LiteralNode,java.lang.Object)");
        check(hasCtor(c, "long", "int", "java.lang.Object"), "declares ctor(long,int,java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
