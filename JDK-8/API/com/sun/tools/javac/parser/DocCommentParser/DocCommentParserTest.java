/*
 * @test
 * @summary com.sun.tools.javac.parser.DocCommentParser conformance: hierarchy and declared members via reflection.
 * @run main DocCommentParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocCommentParserTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.DocCommentParser");
        check(c.getName().equals("com.sun.tools.javac.parser.DocCommentParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addPendingText"), "declares addPendingText");
        check(ms.contains("attrValueChar"), "declares attrValueChar");
        check(ms.contains("blockContent"), "declares blockContent");
        check(ms.contains("blockTag"), "declares blockTag");
        check(ms.contains("blockTags"), "declares blockTags");
        check(ms.contains("entity"), "declares entity");
        check(ms.contains("erroneous"), "declares erroneous");
        check(ms.contains("getFirst"), "declares getFirst");
        check(ms.contains("getSentenceBreak"), "declares getSentenceBreak");
        check(ms.contains("html"), "declares html");
        check(ms.contains("htmlAttrs"), "declares htmlAttrs");
        check(ms.contains("identifier"), "declares identifier");
        check(ms.contains("initTagParsers"), "declares initTagParsers");
        check(ms.contains("inlineContent"), "declares inlineContent");
        check(ms.contains("inlineTag"), "declares inlineTag");
        check(ms.contains("inlineText"), "declares inlineText");
        check(ms.contains("isDecimalDigit"), "declares isDecimalDigit");
        check(ms.contains("isHexDigit"), "declares isHexDigit");
        check(ms.contains("isIdentifierStart"), "declares isIdentifierStart");
        check(ms.contains("isJavaIdentifierStart"), "declares isJavaIdentifierStart");
        check(ms.contains("isSentenceBreak"), "declares isSentenceBreak");
        check(ms.contains("isUnquotedAttrValueTerminator"), "declares isUnquotedAttrValueTerminator");
        check(ms.contains("isWhitespace"), "declares isWhitespace");
        check(ms.contains("newString"), "declares newString");
        check(ms.contains("nextChar"), "declares nextChar");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseMember"), "declares parseMember");
        check(ms.contains("parseParams"), "declares parseParams");
        check(ms.contains("parseType"), "declares parseType");
        check(ms.contains("quotedString"), "declares quotedString");
        check(ms.contains("readIdentifier"), "declares readIdentifier");
        check(ms.contains("readJavaIdentifier"), "declares readJavaIdentifier");
        check(ms.contains("readTagName"), "declares readTagName");
        check(ms.contains("reference"), "declares reference");
        check(ms.contains("skipWhitespace"), "declares skipWhitespace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bp"), "declares field bp");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("buflen"), "declares field buflen");
        check(fs.contains("ch"), "declares field ch");
        check(fs.contains("comment"), "declares field comment");
        check(fs.contains("diagSource"), "declares field diagSource");
        check(fs.contains("fac"), "declares field fac");
        check(fs.contains("htmlBlockTags"), "declares field htmlBlockTags");
        check(fs.contains("lastNonWhite"), "declares field lastNonWhite");
        check(fs.contains("m"), "declares field m");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("newline"), "declares field newline");
        check(fs.contains("sentenceBreaker"), "declares field sentenceBreaker");
        check(fs.contains("tagParsers"), "declares field tagParsers");
        check(fs.contains("textStart"), "declares field textStart");
        check(hasCtor(c, "com.sun.tools.javac.parser.ParserFactory", "com.sun.tools.javac.util.DiagnosticSource", "com.sun.tools.javac.parser.Tokens$Comment"), "declares ctor(com.sun.tools.javac.parser.ParserFactory,com.sun.tools.javac.util.DiagnosticSource,com.sun.tools.javac.parser.Tokens$Comment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
