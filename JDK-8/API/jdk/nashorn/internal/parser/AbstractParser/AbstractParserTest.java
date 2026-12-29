/*
 * @test
 * @summary jdk.nashorn.internal.parser.AbstractParser conformance: hierarchy and declared members via reflection.
 * @run main AbstractParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractParserTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.AbstractParser");
        check(c.getName().equals("jdk.nashorn.internal.parser.AbstractParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("T"), "declares T");
        check(ms.contains("checkDirectiveComment"), "declares checkDirectiveComment");
        check(ms.contains("createIdentNode"), "declares createIdentNode");
        check(ms.contains("error"), "declares error");
        check(ms.contains("expect"), "declares expect");
        check(ms.contains("expectDontAdvance"), "declares expectDontAdvance");
        check(ms.contains("expectMessage"), "declares expectMessage");
        check(ms.contains("expectValue"), "declares expectValue");
        check(ms.contains("getIdent"), "declares getIdent");
        check(ms.contains("getIdentifierName"), "declares getIdentifierName");
        check(ms.contains("getLiteral"), "declares getLiteral");
        check(ms.contains("getToken"), "declares getToken");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("isIdentifierName"), "declares isIdentifierName");
        check(ms.contains("isNonStrictModeIdent"), "declares isNonStrictModeIdent");
        check(ms.contains("message"), "declares message");
        check(ms.contains("next"), "declares next");
        check(ms.contains("nextOrEOL"), "declares nextOrEOL");
        check(ms.contains("nextToken"), "declares nextToken");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("SOURCE_URL_PREFIX"), "declares field SOURCE_URL_PREFIX");
        check(fs.contains("canonicalNames"), "declares field canonicalNames");
        check(fs.contains("errors"), "declares field errors");
        check(fs.contains("finish"), "declares field finish");
        check(fs.contains("isStrictMode"), "declares field isStrictMode");
        check(fs.contains("k"), "declares field k");
        check(fs.contains("last"), "declares field last");
        check(fs.contains("lexer"), "declares field lexer");
        check(fs.contains("line"), "declares field line");
        check(fs.contains("lineOffset"), "declares field lineOffset");
        check(fs.contains("linePosition"), "declares field linePosition");
        check(fs.contains("previousToken"), "declares field previousToken");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("start"), "declares field start");
        check(fs.contains("stream"), "declares field stream");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.runtime.ErrorManager", "boolean", "int"), "declares ctor(jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.runtime.ErrorManager,boolean,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
