/*
 * @test
 * @summary sun.tools.java.Scanner conformance: hierarchy and declared members via reflection.
 * @run main ScannerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScannerTest {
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
        Class<?> c = load("sun.tools.java.Scanner");
        check(c.getName().equals("sun.tools.java.Scanner"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bufferString"), "declares bufferString");
        check(ms.contains("defineKeyword"), "declares defineKeyword");
        check(ms.contains("getEndPos"), "declares getEndPos");
        check(ms.contains("getIdToken"), "declares getIdToken");
        check(ms.contains("growBuffer"), "declares growBuffer");
        check(ms.contains("looksLikeZero"), "declares looksLikeZero");
        check(ms.contains("match"), "declares match");
        check(ms.contains("putc"), "declares putc");
        check(ms.contains("scan"), "declares scan");
        check(ms.contains("scanCharacter"), "declares scanCharacter");
        check(ms.contains("scanDocComment"), "declares scanDocComment");
        check(ms.contains("scanEscapeChar"), "declares scanEscapeChar");
        check(ms.contains("scanIdentifier"), "declares scanIdentifier");
        check(ms.contains("scanNumber"), "declares scanNumber");
        check(ms.contains("scanReal"), "declares scanReal");
        check(ms.contains("scanString"), "declares scanString");
        check(ms.contains("skipComment"), "declares skipComment");
        check(ms.contains("useInputStream"), "declares useInputStream");
        check(ms.contains("xscan"), "declares xscan");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("LINEINC"), "declares field LINEINC");
        check(fs.contains("OFFSETINC"), "declares field OFFSETINC");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("ch"), "declares field ch");
        check(fs.contains("charValue"), "declares field charValue");
        check(fs.contains("count"), "declares field count");
        check(fs.contains("docComment"), "declares field docComment");
        check(fs.contains("doubleValue"), "declares field doubleValue");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("floatValue"), "declares field floatValue");
        check(fs.contains("idValue"), "declares field idValue");
        check(fs.contains("in"), "declares field in");
        check(fs.contains("intValue"), "declares field intValue");
        check(fs.contains("longValue"), "declares field longValue");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("prevPos"), "declares field prevPos");
        check(fs.contains("radix"), "declares field radix");
        check(fs.contains("scanComments"), "declares field scanComments");
        check(fs.contains("stringValue"), "declares field stringValue");
        check(fs.contains("token"), "declares field token");
        check(hasCtor(c, "sun.tools.java.Environment"), "declares ctor(sun.tools.java.Environment)");
        check(hasCtor(c, "sun.tools.java.Environment", "java.io.InputStream"), "declares ctor(sun.tools.java.Environment,java.io.InputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
