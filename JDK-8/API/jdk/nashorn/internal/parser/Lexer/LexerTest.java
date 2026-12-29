/*
 * @test
 * @summary jdk.nashorn.internal.parser.Lexer conformance: hierarchy and declared members via reflection.
 * @run main LexerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LexerTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.Lexer");
        check(c.getName().equals("jdk.nashorn.internal.parser.Lexer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.parser.Scanner"), "superclass jdk.nashorn.internal.parser.Scanner");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("canStartLiteral"), "declares canStartLiteral");
        check(ms.contains("convertDigit"), "declares convertDigit");
        check(ms.contains("editString"), "declares editString");
        check(ms.contains("error"), "declares error");
        check(ms.contains("getValueOf"), "declares getValueOf");
        check(ms.contains("getWhitespaceRegExp"), "declares getWhitespaceRegExp");
        check(ms.contains("hasHereMarker"), "declares hasHereMarker");
        check(ms.contains("hexSequence"), "declares hexSequence");
        check(ms.contains("identifierEqual"), "declares identifierEqual");
        check(ms.contains("isEOL"), "declares isEOL");
        check(ms.contains("isEscapeCharacter"), "declares isEscapeCharacter");
        check(ms.contains("isJSEOL"), "declares isJSEOL");
        check(ms.contains("isJSWhitespace"), "declares isJSWhitespace");
        check(ms.contains("isStringDelimiter"), "declares isStringDelimiter");
        check(ms.contains("isWhitespace"), "declares isWhitespace");
        check(ms.contains("lexify"), "declares lexify");
        check(ms.contains("message"), "declares message");
        check(ms.contains("octalSequence"), "declares octalSequence");
        check(ms.contains("restoreState"), "declares restoreState");
        check(ms.contains("saveState"), "declares saveState");
        check(ms.contains("scanHereString"), "declares scanHereString");
        check(ms.contains("scanIdentifier"), "declares scanIdentifier");
        check(ms.contains("scanIdentifierOrKeyword"), "declares scanIdentifierOrKeyword");
        check(ms.contains("scanLiteral"), "declares scanLiteral");
        check(ms.contains("scanNumber"), "declares scanNumber");
        check(ms.contains("scanRegEx"), "declares scanRegEx");
        check(ms.contains("scanString"), "declares scanString");
        check(ms.contains("scanXMLLiteral"), "declares scanXMLLiteral");
        check(ms.contains("skipComments"), "declares skipComments");
        check(ms.contains("skipEOL"), "declares skipEOL");
        check(ms.contains("skipLine"), "declares skipLine");
        check(ms.contains("skipWhitespace"), "declares skipWhitespace");
        check(ms.contains("unicodeEscape"), "declares unicodeEscape");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("valueOfIdent"), "declares valueOfIdent");
        check(ms.contains("valueOfPattern"), "declares valueOfPattern");
        check(ms.contains("valueOfString"), "declares valueOfString");
        check(ms.contains("valueOfXML"), "declares valueOfXML");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("JAVASCRIPT_WHITESPACE"), "declares field JAVASCRIPT_WHITESPACE");
        check(fs.contains("JAVASCRIPT_WHITESPACE_EOL"), "declares field JAVASCRIPT_WHITESPACE_EOL");
        check(fs.contains("JAVASCRIPT_WHITESPACE_IN_REGEXP"), "declares field JAVASCRIPT_WHITESPACE_IN_REGEXP");
        check(fs.contains("LFCR"), "declares field LFCR");
        check(fs.contains("MAX_INT_L"), "declares field MAX_INT_L");
        check(fs.contains("MIN_INT_L"), "declares field MIN_INT_L");
        check(fs.contains("SPACETAB"), "declares field SPACETAB");
        check(fs.contains("XML_LITERALS"), "declares field XML_LITERALS");
        check(fs.contains("last"), "declares field last");
        check(fs.contains("linePosition"), "declares field linePosition");
        check(fs.contains("nested"), "declares field nested");
        check(fs.contains("pauseOnFunctionBody"), "declares field pauseOnFunctionBody");
        check(fs.contains("pauseOnNextLeftBrace"), "declares field pauseOnNextLeftBrace");
        check(fs.contains("pendingLine"), "declares field pendingLine");
        check(fs.contains("scripting"), "declares field scripting");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("stream"), "declares field stream");
        check(hasCtor(c, "jdk.nashorn.internal.parser.Lexer", "jdk.nashorn.internal.parser.Lexer$State"), "declares ctor(jdk.nashorn.internal.parser.Lexer,jdk.nashorn.internal.parser.Lexer$State)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Source", "int", "int", "jdk.nashorn.internal.parser.TokenStream", "boolean", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.Source,int,int,jdk.nashorn.internal.parser.TokenStream,boolean,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.parser.TokenStream"), "declares ctor(jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.parser.TokenStream)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Source", "jdk.nashorn.internal.parser.TokenStream", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.Source,jdk.nashorn.internal.parser.TokenStream,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
