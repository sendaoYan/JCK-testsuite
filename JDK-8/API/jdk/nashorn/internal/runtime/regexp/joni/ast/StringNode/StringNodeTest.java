/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.StringNode conformance: hierarchy and declared members via reflection.
 * @run main StringNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StringNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.StringNode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.StringNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.Node"), "superclass jdk.nashorn.internal.runtime.regexp.joni.ast.Node");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.StringType"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.StringType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeSplit"), "declares canBeSplit");
        check(ms.contains("cat"), "declares cat");
        check(ms.contains("catCode"), "declares catCode");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("clearAmbig"), "declares clearAmbig");
        check(ms.contains("clearDontGetOptInfo"), "declares clearDontGetOptInfo");
        check(ms.contains("clearRaw"), "declares clearRaw");
        check(ms.contains("clearShared"), "declares clearShared");
        check(ms.contains("createEmpty"), "declares createEmpty");
        check(ms.contains("ensure"), "declares ensure");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isAmbig"), "declares isAmbig");
        check(ms.contains("isDontGetOptInfo"), "declares isDontGetOptInfo");
        check(ms.contains("isRaw"), "declares isRaw");
        check(ms.contains("isShared"), "declares isShared");
        check(ms.contains("length"), "declares length");
        check(ms.contains("modifyEnsure"), "declares modifyEnsure");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setAmbig"), "declares setAmbig");
        check(ms.contains("setDontGetOptInfo"), "declares setDontGetOptInfo");
        check(ms.contains("setRaw"), "declares setRaw");
        check(ms.contains("setShared"), "declares setShared");
        check(ms.contains("splitLastChar"), "declares splitLastChar");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NODE_STR_BUF_SIZE"), "declares field NODE_STR_BUF_SIZE");
        check(fs.contains("NODE_STR_MARGIN"), "declares field NODE_STR_MARGIN");
        check(fs.contains("chars"), "declares field chars");
        check(fs.contains("end"), "declares field end");
        check(fs.contains("flag"), "declares field flag");
        check(fs.contains("p"), "declares field p");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "[C", "int", "int"), "declares ctor([C,int,int)");
        check(hasCtor(c, "char"), "declares ctor(char)");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
