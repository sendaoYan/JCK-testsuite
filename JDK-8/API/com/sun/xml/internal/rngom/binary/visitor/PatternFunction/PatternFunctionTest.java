/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.visitor.PatternFunction conformance: hierarchy and declared members via reflection.
 * @run main PatternFunctionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PatternFunctionTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.visitor.PatternFunction");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.visitor.PatternFunction"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("caseAfter"), "declares caseAfter");
        check(ms.contains("caseAttribute"), "declares caseAttribute");
        check(ms.contains("caseChoice"), "declares caseChoice");
        check(ms.contains("caseData"), "declares caseData");
        check(ms.contains("caseDataExcept"), "declares caseDataExcept");
        check(ms.contains("caseElement"), "declares caseElement");
        check(ms.contains("caseEmpty"), "declares caseEmpty");
        check(ms.contains("caseError"), "declares caseError");
        check(ms.contains("caseGroup"), "declares caseGroup");
        check(ms.contains("caseInterleave"), "declares caseInterleave");
        check(ms.contains("caseList"), "declares caseList");
        check(ms.contains("caseNotAllowed"), "declares caseNotAllowed");
        check(ms.contains("caseOneOrMore"), "declares caseOneOrMore");
        check(ms.contains("caseRef"), "declares caseRef");
        check(ms.contains("caseText"), "declares caseText");
        check(ms.contains("caseValue"), "declares caseValue");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
