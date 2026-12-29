/*
 * @test
 * @summary jdk.nashorn.internal.runtime.GlobalFunctions conformance: hierarchy and declared members via reflection.
 * @run main GlobalFunctionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GlobalFunctionsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.GlobalFunctions");
        check(c.getName().equals("jdk.nashorn.internal.runtime.GlobalFunctions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("anonymous"), "declares anonymous");
        check(ms.contains("decodeURI"), "declares decodeURI");
        check(ms.contains("decodeURIComponent"), "declares decodeURIComponent");
        check(ms.contains("encodeURI"), "declares encodeURI");
        check(ms.contains("encodeURIComponent"), "declares encodeURIComponent");
        check(ms.contains("escape"), "declares escape");
        check(ms.contains("fastDigit"), "declares fastDigit");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("isFinite"), "declares isFinite");
        check(ms.contains("isNaN"), "declares isNaN");
        check(ms.contains("parseFloat"), "declares parseFloat");
        check(ms.contains("parseInt"), "declares parseInt");
        check(ms.contains("parseIntInternal"), "declares parseIntInternal");
        check(ms.contains("unescape"), "declares unescape");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANONYMOUS"), "declares field ANONYMOUS");
        check(fs.contains("DECODE_URI"), "declares field DECODE_URI");
        check(fs.contains("DECODE_URICOMPONENT"), "declares field DECODE_URICOMPONENT");
        check(fs.contains("ENCODE_URI"), "declares field ENCODE_URI");
        check(fs.contains("ENCODE_URICOMPONENT"), "declares field ENCODE_URICOMPONENT");
        check(fs.contains("ESCAPE"), "declares field ESCAPE");
        check(fs.contains("IS_FINITE"), "declares field IS_FINITE");
        check(fs.contains("IS_NAN"), "declares field IS_NAN");
        check(fs.contains("IS_NAN_D"), "declares field IS_NAN_D");
        check(fs.contains("IS_NAN_I"), "declares field IS_NAN_I");
        check(fs.contains("IS_NAN_J"), "declares field IS_NAN_J");
        check(fs.contains("PARSEFLOAT"), "declares field PARSEFLOAT");
        check(fs.contains("PARSEINT"), "declares field PARSEINT");
        check(fs.contains("PARSEINT_I"), "declares field PARSEINT_I");
        check(fs.contains("PARSEINT_O"), "declares field PARSEINT_O");
        check(fs.contains("PARSEINT_OI"), "declares field PARSEINT_OI");
        check(fs.contains("PARSEINT_Z"), "declares field PARSEINT_Z");
        check(fs.contains("UNESCAPE"), "declares field UNESCAPE");
        check(fs.contains("UNESCAPED"), "declares field UNESCAPED");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
