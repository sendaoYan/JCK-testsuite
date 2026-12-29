/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.host.SchemaBuilderHost conformance: hierarchy and declared members via reflection.
 * @run main SchemaBuilderHostTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaBuilderHostTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.host.SchemaBuilderHost");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.host.SchemaBuilderHost"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.rngom.parse.host.Base"), "superclass com.sun.xml.internal.rngom.parse.host.Base");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.ast.builder.SchemaBuilder"), "implements com.sun.xml.internal.rngom.ast.builder.SchemaBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotateAfter"), "declares annotateAfter");
        check(ms.contains("commentAfter"), "declares commentAfter");
        check(ms.contains("expandPattern"), "declares expandPattern");
        check(ms.contains("getNameClassBuilder"), "declares getNameClassBuilder");
        check(ms.contains("makeAnnotations"), "declares makeAnnotations");
        check(ms.contains("makeAttribute"), "declares makeAttribute");
        check(ms.contains("makeChoice"), "declares makeChoice");
        check(ms.contains("makeCommentList"), "declares makeCommentList");
        check(ms.contains("makeDataPatternBuilder"), "declares makeDataPatternBuilder");
        check(ms.contains("makeElement"), "declares makeElement");
        check(ms.contains("makeElementAnnotationBuilder"), "declares makeElementAnnotationBuilder");
        check(ms.contains("makeEmpty"), "declares makeEmpty");
        check(ms.contains("makeErrorPattern"), "declares makeErrorPattern");
        check(ms.contains("makeExternalRef"), "declares makeExternalRef");
        check(ms.contains("makeGrammar"), "declares makeGrammar");
        check(ms.contains("makeGroup"), "declares makeGroup");
        check(ms.contains("makeInterleave"), "declares makeInterleave");
        check(ms.contains("makeList"), "declares makeList");
        check(ms.contains("makeLocation"), "declares makeLocation");
        check(ms.contains("makeMixed"), "declares makeMixed");
        check(ms.contains("makeNotAllowed"), "declares makeNotAllowed");
        check(ms.contains("makeOneOrMore"), "declares makeOneOrMore");
        check(ms.contains("makeOptional"), "declares makeOptional");
        check(ms.contains("makeText"), "declares makeText");
        check(ms.contains("makeValue"), "declares makeValue");
        check(ms.contains("makeZeroOrMore"), "declares makeZeroOrMore");
        check(ms.contains("usesComments"), "declares usesComments");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("lhs"), "declares field lhs");
        check(fs.contains("rhs"), "declares field rhs");
        check(hasCtor(c, "com.sun.xml.internal.rngom.ast.builder.SchemaBuilder", "com.sun.xml.internal.rngom.ast.builder.SchemaBuilder"), "declares ctor(com.sun.xml.internal.rngom.ast.builder.SchemaBuilder,com.sun.xml.internal.rngom.ast.builder.SchemaBuilder)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
