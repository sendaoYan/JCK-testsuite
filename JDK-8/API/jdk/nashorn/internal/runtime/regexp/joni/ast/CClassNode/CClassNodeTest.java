/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.ast.CClassNode conformance: hierarchy and declared members via reflection.
 * @run main CClassNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CClassNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.ast.CClassNode");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.CClassNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.regexp.joni.ast.Node"), "superclass jdk.nashorn.internal.runtime.regexp.joni.ast.Node");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllMultiByteRange"), "declares addAllMultiByteRange");
        check(ms.contains("addCType"), "declares addCType");
        check(ms.contains("addCTypeByRange"), "declares addCTypeByRange");
        check(ms.contains("addCodeRange"), "declares addCodeRange");
        check(ms.contains("addCodeRangeToBuf"), "declares addCodeRangeToBuf");
        check(ms.contains("and"), "declares and");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("clearNot"), "declares clearNot");
        check(ms.contains("clearNotFlag"), "declares clearNotFlag");
        check(ms.contains("clearShare"), "declares clearShare");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("flagsToString"), "declares flagsToString");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isCodeInCC"), "declares isCodeInCC");
        check(ms.contains("isCodeInCCLength"), "declares isCodeInCCLength");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("isNot"), "declares isNot");
        check(ms.contains("isShare"), "declares isShare");
        check(ms.contains("nextStateClass"), "declares nextStateClass");
        check(ms.contains("nextStateValue"), "declares nextStateValue");
        check(ms.contains("or"), "declares or");
        check(ms.contains("setNot"), "declares setNot");
        check(ms.contains("setShare"), "declares setShare");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AsciiCtypeTable"), "declares field AsciiCtypeTable");
        check(fs.contains("FLAG_NCCLASS_NOT"), "declares field FLAG_NCCLASS_NOT");
        check(fs.contains("FLAG_NCCLASS_SHARE"), "declares field FLAG_NCCLASS_SHARE");
        check(fs.contains("bs"), "declares field bs");
        check(fs.contains("ctype"), "declares field ctype");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("mbuf"), "declares field mbuf");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
