/*
 * @test
 * @summary jdk.nashorn.internal.runtime.ScriptRuntime conformance: hierarchy and declared members via reflection.
 * @run main ScriptRuntimeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptRuntimeTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.ScriptRuntime");
        check(c.getName().equals("jdk.nashorn.internal.runtime.ScriptRuntime"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("ADD"), "declares ADD");
        check(ms.contains("DEBUGGER"), "declares DEBUGGER");
        check(ms.contains("DELETE"), "declares DELETE");
        check(ms.contains("EQ"), "declares EQ");
        check(ms.contains("EQ_STRICT"), "declares EQ_STRICT");
        check(ms.contains("FAIL_DELETE"), "declares FAIL_DELETE");
        check(ms.contains("GE"), "declares GE");
        check(ms.contains("GT"), "declares GT");
        check(ms.contains("IN"), "declares IN");
        check(ms.contains("INSTANCEOF"), "declares INSTANCEOF");
        check(ms.contains("LE"), "declares LE");
        check(ms.contains("LT"), "declares LT");
        check(ms.contains("NE"), "declares NE");
        check(ms.contains("NEW"), "declares NEW");
        check(ms.contains("NE_STRICT"), "declares NE_STRICT");
        check(ms.contains("REFERENCE_ERROR"), "declares REFERENCE_ERROR");
        check(ms.contains("SLOW_DELETE"), "declares SLOW_DELETE");
        check(ms.contains("TYPEOF"), "declares TYPEOF");
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("areBothString"), "declares areBothString");
        check(ms.contains("builtinObjectToString"), "declares builtinObjectToString");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("equalBooleanToAny"), "declares equalBooleanToAny");
        check(ms.contains("equalDifferentTypeValues"), "declares equalDifferentTypeValues");
        check(ms.contains("equalNumberOrStringToObject"), "declares equalNumberOrStringToObject");
        check(ms.contains("equalNumberToString"), "declares equalNumberToString");
        check(ms.contains("equalSameTypeValues"), "declares equalSameTypeValues");
        check(ms.contains("equalValues"), "declares equalValues");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("invalidateReservedBuiltinName"), "declares invalidateReservedBuiltinName");
        check(ms.contains("isJSWhitespace"), "declares isJSWhitespace");
        check(ms.contains("isNumberAndString"), "declares isNumberAndString");
        check(ms.contains("isNumberOrStringAndObject"), "declares isNumberOrStringAndObject");
        check(ms.contains("isUndefinedAndNull"), "declares isUndefinedAndNull");
        check(ms.contains("mergeScope"), "declares mergeScope");
        check(ms.contains("openWith"), "declares openWith");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("sameValue"), "declares sameValue");
        check(ms.contains("strictEquals"), "declares strictEquals");
        check(ms.contains("switchTagAsInt"), "declares switchTagAsInt");
        check(ms.contains("throwConstTypeError"), "declares throwConstTypeError");
        check(ms.contains("throwReferenceError"), "declares throwReferenceError");
        check(ms.contains("toPropertyIterator"), "declares toPropertyIterator");
        check(ms.contains("toValueIterator"), "declares toValueIterator");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADD"), "declares field ADD");
        check(fs.contains("APPLY"), "declares field APPLY");
        check(fs.contains("EMPTY"), "declares field EMPTY");
        check(fs.contains("EMPTY_ARRAY"), "declares field EMPTY_ARRAY");
        check(fs.contains("EQ_STRICT"), "declares field EQ_STRICT");
        check(fs.contains("INVALIDATE_RESERVED_BUILTIN_NAME"), "declares field INVALIDATE_RESERVED_BUILTIN_NAME");
        check(fs.contains("MERGE_SCOPE"), "declares field MERGE_SCOPE");
        check(fs.contains("OPEN_WITH"), "declares field OPEN_WITH");
        check(fs.contains("THROW_CONST_TYPE_ERROR"), "declares field THROW_CONST_TYPE_ERROR");
        check(fs.contains("THROW_REFERENCE_ERROR"), "declares field THROW_REFERENCE_ERROR");
        check(fs.contains("TO_PROPERTY_ITERATOR"), "declares field TO_PROPERTY_ITERATOR");
        check(fs.contains("TO_VALUE_ITERATOR"), "declares field TO_VALUE_ITERATOR");
        check(fs.contains("UNDEFINED"), "declares field UNDEFINED");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
