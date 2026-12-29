/*
 * @test
 * @summary jdk.nashorn.internal.ir.RuntimeNode.Request conformance: hierarchy and declared members via reflection.
 * @run main RequestTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RequestTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.RuntimeNode$Request");
        check(c.getName().equals("jdk.nashorn.internal.ir.RuntimeNode$Request"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canSpecialize"), "declares canSpecialize");
        check(ms.contains("getArity"), "declares getArity");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getTokenType"), "declares getTokenType");
        check(ms.contains("invert"), "declares invert");
        check(ms.contains("isComparison"), "declares isComparison");
        check(ms.contains("isEQ"), "declares isEQ");
        check(ms.contains("isNE"), "declares isNE");
        check(ms.contains("isStrict"), "declares isStrict");
        check(ms.contains("isUndefinedCheck"), "declares isUndefinedCheck");
        check(ms.contains("nonStrictName"), "declares nonStrictName");
        check(ms.contains("requestFor"), "declares requestFor");
        check(ms.contains("reverse"), "declares reverse");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADD"), "declares field ADD");
        check(fs.contains("DEBUGGER"), "declares field DEBUGGER");
        check(fs.contains("DELETE"), "declares field DELETE");
        check(fs.contains("EQ"), "declares field EQ");
        check(fs.contains("EQ_STRICT"), "declares field EQ_STRICT");
        check(fs.contains("FAIL_DELETE"), "declares field FAIL_DELETE");
        check(fs.contains("GE"), "declares field GE");
        check(fs.contains("GT"), "declares field GT");
        check(fs.contains("IN"), "declares field IN");
        check(fs.contains("INSTANCEOF"), "declares field INSTANCEOF");
        check(fs.contains("IS_NOT_UNDEFINED"), "declares field IS_NOT_UNDEFINED");
        check(fs.contains("IS_UNDEFINED"), "declares field IS_UNDEFINED");
        check(fs.contains("LE"), "declares field LE");
        check(fs.contains("LT"), "declares field LT");
        check(fs.contains("NE"), "declares field NE");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NE_STRICT"), "declares field NE_STRICT");
        check(fs.contains("REFERENCE_ERROR"), "declares field REFERENCE_ERROR");
        check(fs.contains("SLOW_DELETE"), "declares field SLOW_DELETE");
        check(fs.contains("TYPEOF"), "declares field TYPEOF");
        check(fs.contains("arity"), "declares field arity");
        check(fs.contains("canSpecialize"), "declares field canSpecialize");
        check(fs.contains("returnType"), "declares field returnType");
        check(fs.contains("tokenType"), "declares field tokenType");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "jdk.nashorn.internal.parser.TokenType", "jdk.nashorn.internal.codegen.types.Type", "int"), "declares ctor(java.lang.String,int,jdk.nashorn.internal.parser.TokenType,jdk.nashorn.internal.codegen.types.Type,int)");
        check(hasCtor(c, "java.lang.String", "int", "jdk.nashorn.internal.parser.TokenType", "jdk.nashorn.internal.codegen.types.Type", "int", "boolean"), "declares ctor(java.lang.String,int,jdk.nashorn.internal.parser.TokenType,jdk.nashorn.internal.codegen.types.Type,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
