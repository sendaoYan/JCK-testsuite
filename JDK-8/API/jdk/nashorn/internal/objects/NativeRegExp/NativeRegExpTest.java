/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeRegExp conformance: hierarchy and declared members via reflection.
 * @run main NativeRegExpTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeRegExpTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeRegExp");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeRegExp"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("G$lastIndex"), "declares G$lastIndex");
        check(ms.contains("S$lastIndex"), "declares S$lastIndex");
        check(ms.contains("appendReplacement"), "declares appendReplacement");
        check(ms.contains("callReplaceValue"), "declares callReplaceValue");
        check(ms.contains("checkRegExp"), "declares checkRegExp");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("exec"), "declares exec");
        check(ms.contains("execInner"), "declares execInner");
        check(ms.contains("execSplit"), "declares execSplit");
        check(ms.contains("flatRegExp"), "declares flatRegExp");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getFlagString"), "declares getFlagString");
        check(ms.contains("getGlobal"), "declares getGlobal");
        check(ms.contains("getGroup1"), "declares getGroup1");
        check(ms.contains("getGroup2"), "declares getGroup2");
        check(ms.contains("getGroup3"), "declares getGroup3");
        check(ms.contains("getGroup4"), "declares getGroup4");
        check(ms.contains("getGroup5"), "declares getGroup5");
        check(ms.contains("getGroup6"), "declares getGroup6");
        check(ms.contains("getGroup7"), "declares getGroup7");
        check(ms.contains("getGroup8"), "declares getGroup8");
        check(ms.contains("getGroup9"), "declares getGroup9");
        check(ms.contains("getLastIndex"), "declares getLastIndex");
        check(ms.contains("getLastIndexObject"), "declares getLastIndexObject");
        check(ms.contains("getLastInput"), "declares getLastInput");
        check(ms.contains("getLastMatch"), "declares getLastMatch");
        check(ms.contains("getLastMultiline"), "declares getLastMultiline");
        check(ms.contains("getLastParen"), "declares getLastParen");
        check(ms.contains("getLeftContext"), "declares getLeftContext");
        check(ms.contains("getRegExp"), "declares getRegExp");
        check(ms.contains("getReplaceValueInvoker"), "declares getReplaceValueInvoker");
        check(ms.contains("getRightContext"), "declares getRightContext");
        check(ms.contains("global"), "declares global");
        check(ms.contains("groups"), "declares groups");
        check(ms.contains("ignoreCase"), "declares ignoreCase");
        check(ms.contains("multiline"), "declares multiline");
        check(ms.contains("newRegExp"), "declares newRegExp");
        check(ms.contains("replace"), "declares replace");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("search"), "declares search");
        check(ms.contains("setLastIndex"), "declares setLastIndex");
        check(ms.contains("setRegExp"), "declares setRegExp");
        check(ms.contains("source"), "declares source");
        check(ms.contains("split"), "declares split");
        check(ms.contains("test"), "declares test");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("REPLACE_VALUE"), "declares field REPLACE_VALUE");
        check(fs.contains("globalObject"), "declares field globalObject");
        check(fs.contains("lastIndex"), "declares field lastIndex");
        check(fs.contains("regexp"), "declares field regexp");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.lang.String,java.lang.String,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "jdk.nashorn.internal.objects.Global", "jdk.nashorn.internal.runtime.ScriptObject"), "declares ctor(java.lang.String,java.lang.String,jdk.nashorn.internal.objects.Global,jdk.nashorn.internal.runtime.ScriptObject)");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.lang.String,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeRegExp"), "declares ctor(jdk.nashorn.internal.objects.NativeRegExp)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
