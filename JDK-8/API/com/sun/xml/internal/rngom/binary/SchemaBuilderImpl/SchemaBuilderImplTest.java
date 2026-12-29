/*
 * @test
 * @summary com.sun.xml.internal.rngom.binary.SchemaBuilderImpl conformance: hierarchy and declared members via reflection.
 * @run main SchemaBuilderImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaBuilderImplTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.binary.SchemaBuilderImpl");
        check(c.getName().equals("com.sun.xml.internal.rngom.binary.SchemaBuilderImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.rngom.ast.builder.CommentList"), "implements com.sun.xml.internal.rngom.ast.builder.CommentList");
        check(in.contains("com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder"), "implements com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder");
        check(in.contains("com.sun.xml.internal.rngom.ast.builder.SchemaBuilder"), "implements com.sun.xml.internal.rngom.ast.builder.SchemaBuilder");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttribute"), "declares addAttribute");
        check(ms.contains("addComment"), "declares addComment");
        check(ms.contains("addElement"), "declares addElement");
        check(ms.contains("addLeadingComment"), "declares addLeadingComment");
        check(ms.contains("addText"), "declares addText");
        check(ms.contains("annotate"), "declares annotate");
        check(ms.contains("annotateAfter"), "declares annotateAfter");
        check(ms.contains("commentAfter"), "declares commentAfter");
        check(ms.contains("error"), "declares error");
        check(ms.contains("expandPattern"), "declares expandPattern");
        check(ms.contains("getNameClassBuilder"), "declares getNameClassBuilder");
        check(ms.contains("makeAnnotations"), "declares makeAnnotations");
        check(ms.contains("makeAttribute"), "declares makeAttribute");
        check(ms.contains("makeChoice"), "declares makeChoice");
        check(ms.contains("makeCommentList"), "declares makeCommentList");
        check(ms.contains("makeDataPatternBuilder"), "declares makeDataPatternBuilder");
        check(ms.contains("makeElement"), "declares makeElement");
        check(ms.contains("makeElementAnnotation"), "declares makeElementAnnotation");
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
        check(ms.contains("noteError"), "declares noteError");
        check(ms.contains("usesComments"), "declares usesComments");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("datatypeLibraryFactory"), "declares field datatypeLibraryFactory");
        check(fs.contains("eh"), "declares field eh");
        check(fs.contains("hadError"), "declares field hadError");
        check(fs.contains("inheritNs"), "declares field inheritNs");
        check(fs.contains("localizer"), "declares field localizer");
        check(fs.contains("ncb"), "declares field ncb");
        check(fs.contains("openIncludes"), "declares field openIncludes");
        check(fs.contains("parent"), "declares field parent");
        check(fs.contains("pb"), "declares field pb");
        check(hasCtor(c, "java.lang.String", "java.lang.String", "com.sun.xml.internal.rngom.binary.SchemaBuilderImpl"), "declares ctor(java.lang.String,java.lang.String,com.sun.xml.internal.rngom.binary.SchemaBuilderImpl)");
        check(hasCtor(c, "org.xml.sax.ErrorHandler"), "declares ctor(org.xml.sax.ErrorHandler)");
        check(hasCtor(c, "org.xml.sax.ErrorHandler", "org.relaxng.datatype.DatatypeLibraryFactory", "com.sun.xml.internal.rngom.binary.SchemaPatternBuilder"), "declares ctor(org.xml.sax.ErrorHandler,org.relaxng.datatype.DatatypeLibraryFactory,com.sun.xml.internal.rngom.binary.SchemaPatternBuilder)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
