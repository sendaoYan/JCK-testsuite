/*
 * @test
 * @summary com.sun.tools.javac.parser.Tokens.TokenKind conformance: hierarchy and declared members via reflection.
 * @run main TokenKindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TokenKindTest {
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
        Class<?> c = load("com.sun.tools.javac.parser.Tokens$TokenKind");
        check(c.getName().equals("com.sun.tools.javac.parser.Tokens$TokenKind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.api.Formattable"), "implements com.sun.tools.javac.api.Formattable");
        check(in.contains("com.sun.tools.javac.util.Filter"), "implements com.sun.tools.javac.util.Filter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accepts"), "declares accepts");
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("AMP"), "declares field AMP");
        check(fs.contains("AMPAMP"), "declares field AMPAMP");
        check(fs.contains("AMPEQ"), "declares field AMPEQ");
        check(fs.contains("ARROW"), "declares field ARROW");
        check(fs.contains("ASSERT"), "declares field ASSERT");
        check(fs.contains("BANG"), "declares field BANG");
        check(fs.contains("BANGEQ"), "declares field BANGEQ");
        check(fs.contains("BAR"), "declares field BAR");
        check(fs.contains("BARBAR"), "declares field BARBAR");
        check(fs.contains("BAREQ"), "declares field BAREQ");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BREAK"), "declares field BREAK");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CARET"), "declares field CARET");
        check(fs.contains("CARETEQ"), "declares field CARETEQ");
        check(fs.contains("CASE"), "declares field CASE");
        check(fs.contains("CATCH"), "declares field CATCH");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("CHARLITERAL"), "declares field CHARLITERAL");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("COLCOL"), "declares field COLCOL");
        check(fs.contains("COLON"), "declares field COLON");
        check(fs.contains("COMMA"), "declares field COMMA");
        check(fs.contains("CONST"), "declares field CONST");
        check(fs.contains("CONTINUE"), "declares field CONTINUE");
        check(fs.contains("CUSTOM"), "declares field CUSTOM");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DO"), "declares field DO");
        check(fs.contains("DOT"), "declares field DOT");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("DOUBLELITERAL"), "declares field DOUBLELITERAL");
        check(fs.contains("ELLIPSIS"), "declares field ELLIPSIS");
        check(fs.contains("ELSE"), "declares field ELSE");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("EQ"), "declares field EQ");
        check(fs.contains("EQEQ"), "declares field EQEQ");
        check(fs.contains("ERROR"), "declares field ERROR");
        check(fs.contains("EXTENDS"), "declares field EXTENDS");
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("FINAL"), "declares field FINAL");
        check(fs.contains("FINALLY"), "declares field FINALLY");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("FLOATLITERAL"), "declares field FLOATLITERAL");
        check(fs.contains("FOR"), "declares field FOR");
        check(fs.contains("GOTO"), "declares field GOTO");
        check(fs.contains("GT"), "declares field GT");
        check(fs.contains("GTEQ"), "declares field GTEQ");
        check(fs.contains("GTGT"), "declares field GTGT");
        check(fs.contains("GTGTEQ"), "declares field GTGTEQ");
        check(fs.contains("GTGTGT"), "declares field GTGTGT");
        check(fs.contains("GTGTGTEQ"), "declares field GTGTGTEQ");
        check(fs.contains("IDENTIFIER"), "declares field IDENTIFIER");
        check(fs.contains("IF"), "declares field IF");
        check(fs.contains("IMPLEMENTS"), "declares field IMPLEMENTS");
        check(fs.contains("IMPORT"), "declares field IMPORT");
        check(fs.contains("INSTANCEOF"), "declares field INSTANCEOF");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("INTLITERAL"), "declares field INTLITERAL");
        check(fs.contains("LBRACE"), "declares field LBRACE");
        check(fs.contains("LBRACKET"), "declares field LBRACKET");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("LONGLITERAL"), "declares field LONGLITERAL");
        check(fs.contains("LPAREN"), "declares field LPAREN");
        check(fs.contains("LT"), "declares field LT");
        check(fs.contains("LTEQ"), "declares field LTEQ");
        check(fs.contains("LTLT"), "declares field LTLT");
        check(fs.contains("LTLTEQ"), "declares field LTLTEQ");
        check(fs.contains("MONKEYS_AT"), "declares field MONKEYS_AT");
        check(fs.contains("NATIVE"), "declares field NATIVE");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PERCENT"), "declares field PERCENT");
        check(fs.contains("PERCENTEQ"), "declares field PERCENTEQ");
        check(fs.contains("PLUS"), "declares field PLUS");
        check(fs.contains("PLUSEQ"), "declares field PLUSEQ");
        check(fs.contains("PLUSPLUS"), "declares field PLUSPLUS");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("QUES"), "declares field QUES");
        check(fs.contains("RBRACE"), "declares field RBRACE");
        check(fs.contains("RBRACKET"), "declares field RBRACKET");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("RPAREN"), "declares field RPAREN");
        check(fs.contains("SEMI"), "declares field SEMI");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("SLASH"), "declares field SLASH");
        check(fs.contains("SLASHEQ"), "declares field SLASHEQ");
        check(fs.contains("STAR"), "declares field STAR");
        check(fs.contains("STAREQ"), "declares field STAREQ");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("STRICTFP"), "declares field STRICTFP");
        check(fs.contains("STRINGLITERAL"), "declares field STRINGLITERAL");
        check(fs.contains("SUB"), "declares field SUB");
        check(fs.contains("SUBEQ"), "declares field SUBEQ");
        check(fs.contains("SUBSUB"), "declares field SUBSUB");
        check(fs.contains("SUPER"), "declares field SUPER");
        check(fs.contains("SWITCH"), "declares field SWITCH");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("THIS"), "declares field THIS");
        check(fs.contains("THROW"), "declares field THROW");
        check(fs.contains("THROWS"), "declares field THROWS");
        check(fs.contains("TILDE"), "declares field TILDE");
        check(fs.contains("TRANSIENT"), "declares field TRANSIENT");
        check(fs.contains("TRUE"), "declares field TRUE");
        check(fs.contains("TRY"), "declares field TRY");
        check(fs.contains("UNDERSCORE"), "declares field UNDERSCORE");
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("VOLATILE"), "declares field VOLATILE");
        check(fs.contains("WHILE"), "declares field WHILE");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "com.sun.tools.javac.parser.Tokens$Token$Tag"), "declares ctor(java.lang.String,int,com.sun.tools.javac.parser.Tokens$Token$Tag)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String", "com.sun.tools.javac.parser.Tokens$Token$Tag"), "declares ctor(java.lang.String,int,java.lang.String,com.sun.tools.javac.parser.Tokens$Token$Tag)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
