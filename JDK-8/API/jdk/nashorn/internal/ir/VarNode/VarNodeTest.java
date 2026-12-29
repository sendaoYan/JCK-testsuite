/*
 * @test
 * @summary jdk.nashorn.internal.ir.VarNode conformance: hierarchy and declared members via reflection.
 * @run main VarNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class VarNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.VarNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.VarNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Statement"), "superclass jdk.nashorn.internal.ir.Statement");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.Assignment"), "implements jdk.nashorn.internal.ir.Assignment");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("getAssignmentDest"), "declares getAssignmentDest");
        check(ms.contains("getAssignmentSource"), "declares getAssignmentSource");
        check(ms.contains("getFlag"), "declares getFlag");
        check(ms.contains("getInit"), "declares getInit");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSymbolFlags"), "declares getSymbolFlags");
        check(ms.contains("hasInit"), "declares hasInit");
        check(ms.contains("isAssignment"), "declares isAssignment");
        check(ms.contains("isBlockScoped"), "declares isBlockScoped");
        check(ms.contains("isConst"), "declares isConst");
        check(ms.contains("isFunctionDeclaration"), "declares isFunctionDeclaration");
        check(ms.contains("isLet"), "declares isLet");
        check(ms.contains("setAssignmentDest"), "declares setAssignmentDest");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setInit"), "declares setInit");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IS_CONST"), "declares field IS_CONST");
        check(fs.contains("IS_LAST_FUNCTION_DECLARATION"), "declares field IS_LAST_FUNCTION_DECLARATION");
        check(fs.contains("IS_LET"), "declares field IS_LET");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("init"), "declares field init");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.IdentNode", "jdk.nashorn.internal.ir.Expression"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.IdentNode,jdk.nashorn.internal.ir.Expression)");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.IdentNode", "jdk.nashorn.internal.ir.Expression", "int"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.IdentNode,jdk.nashorn.internal.ir.Expression,int)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.VarNode", "jdk.nashorn.internal.ir.IdentNode", "jdk.nashorn.internal.ir.Expression", "int"), "declares ctor(jdk.nashorn.internal.ir.VarNode,jdk.nashorn.internal.ir.IdentNode,jdk.nashorn.internal.ir.Expression,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
