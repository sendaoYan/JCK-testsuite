/*
 * @test
 * @summary jdk.nashorn.internal.ir.IndexNode conformance: hierarchy and declared members via reflection.
 * @run main IndexNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IndexNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.IndexNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.IndexNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.BaseNode"), "superclass jdk.nashorn.internal.ir.BaseNode");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getIndex"), "declares getIndex");
        check(ms.contains("setBase"), "declares setBase");
        check(ms.contains("setIndex"), "declares setIndex");
        check(ms.contains("setIsFunction"), "declares setIsFunction");
        check(ms.contains("setProgramPoint"), "declares setProgramPoint");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("index"), "declares field index");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "jdk.nashorn.internal.ir.IndexNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Expression", "boolean", "jdk.nashorn.internal.codegen.types.Type", "int"), "declares ctor(jdk.nashorn.internal.ir.IndexNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Expression,boolean,jdk.nashorn.internal.codegen.types.Type,int)");
        check(hasCtor(c, "long", "int", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Expression"), "declares ctor(long,int,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Expression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
