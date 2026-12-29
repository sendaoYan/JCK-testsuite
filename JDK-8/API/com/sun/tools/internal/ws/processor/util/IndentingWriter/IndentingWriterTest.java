/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.util.IndentingWriter conformance: hierarchy and declared members via reflection.
 * @run main IndentingWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class IndentingWriterTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.util.IndentingWriter");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.util.IndentingWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.io.BufferedWriter"), "superclass java.io.BufferedWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canEncode"), "declares canEncode");
        check(ms.contains("checkWrite"), "declares checkWrite");
        check(ms.contains("indentIn"), "declares indentIn");
        check(ms.contains("indentOut"), "declares indentOut");
        check(ms.contains("newLine"), "declares newLine");
        check(ms.contains("p"), "declares p");
        check(ms.contains("pF"), "declares pF");
        check(ms.contains("pFln"), "declares pFln");
        check(ms.contains("pI"), "declares pI");
        check(ms.contains("pM"), "declares pM");
        check(ms.contains("pMO"), "declares pMO");
        check(ms.contains("pMOln"), "declares pMOln");
        check(ms.contains("pMln"), "declares pMln");
        check(ms.contains("pMlnI"), "declares pMlnI");
        check(ms.contains("pO"), "declares pO");
        check(ms.contains("pOln"), "declares pOln");
        check(ms.contains("pOlnI"), "declares pOlnI");
        check(ms.contains("pln"), "declares pln");
        check(ms.contains("plnI"), "declares plnI");
        check(ms.contains("write"), "declares write");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("beginningOfLine"), "declares field beginningOfLine");
        check(fs.contains("currentIndent"), "declares field currentIndent");
        check(fs.contains("indentStep"), "declares field indentStep");
        check(hasCtor(c, "java.io.Writer"), "declares ctor(java.io.Writer)");
        check(hasCtor(c, "java.io.Writer", "int"), "declares ctor(java.io.Writer,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
