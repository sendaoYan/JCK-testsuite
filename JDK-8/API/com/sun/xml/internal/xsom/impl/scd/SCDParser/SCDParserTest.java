/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.scd.SCDParser conformance: hierarchy and declared members via reflection.
 * @run main SCDParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SCDParserTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.scd.SCDParser");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.scd.SCDParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.impl.scd.SCDParserConstants"), "implements com.sun.xml.internal.xsom.impl.scd.SCDParserConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("NameOrWildcard"), "declares NameOrWildcard");
        check(ms.contains("NameOrWildcardOrAnonymous"), "declares NameOrWildcardOrAnonymous");
        check(ms.contains("Predicate"), "declares Predicate");
        check(ms.contains("Prefix"), "declares Prefix");
        check(ms.contains("QName"), "declares QName");
        check(ms.contains("ReInit"), "declares ReInit");
        check(ms.contains("RelativeSchemaComponentPath"), "declares RelativeSchemaComponentPath");
        check(ms.contains("Step"), "declares Step");
        check(ms.contains("disable_tracing"), "declares disable_tracing");
        check(ms.contains("enable_tracing"), "declares enable_tracing");
        check(ms.contains("generateParseException"), "declares generateParseException");
        check(ms.contains("getNextToken"), "declares getNextToken");
        check(ms.contains("getToken"), "declares getToken");
        check(ms.contains("jj_consume_token"), "declares jj_consume_token");
        check(ms.contains("jj_la1_0"), "declares jj_la1_0");
        check(ms.contains("jj_la1_1"), "declares jj_la1_1");
        check(ms.contains("jj_ntk"), "declares jj_ntk");
        check(ms.contains("resolvePrefix"), "declares resolvePrefix");
        check(ms.contains("trim"), "declares trim");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("jj_expentries"), "declares field jj_expentries");
        check(fs.contains("jj_expentry"), "declares field jj_expentry");
        check(fs.contains("jj_gen"), "declares field jj_gen");
        check(fs.contains("jj_input_stream"), "declares field jj_input_stream");
        check(fs.contains("jj_kind"), "declares field jj_kind");
        check(fs.contains("jj_la1"), "declares field jj_la1");
        check(fs.contains("jj_la1_0"), "declares field jj_la1_0");
        check(fs.contains("jj_la1_1"), "declares field jj_la1_1");
        check(fs.contains("jj_nt"), "declares field jj_nt");
        check(fs.contains("jj_ntk"), "declares field jj_ntk");
        check(fs.contains("nsc"), "declares field nsc");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("token_source"), "declares field token_source");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.scd.SCDParserTokenManager"), "declares ctor(com.sun.xml.internal.xsom.impl.scd.SCDParserTokenManager)");
        check(hasCtor(c, "java.io.InputStream"), "declares ctor(java.io.InputStream)");
        check(hasCtor(c, "java.io.InputStream", "java.lang.String"), "declares ctor(java.io.InputStream,java.lang.String)");
        check(hasCtor(c, "java.io.Reader"), "declares ctor(java.io.Reader)");
        check(hasCtor(c, "java.lang.String", "javax.xml.namespace.NamespaceContext"), "declares ctor(java.lang.String,javax.xml.namespace.NamespaceContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
