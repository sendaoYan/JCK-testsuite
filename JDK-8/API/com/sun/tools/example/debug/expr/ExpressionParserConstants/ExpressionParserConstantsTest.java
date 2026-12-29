/*
 * @test
 * @summary com.sun.tools.example.debug.expr.ExpressionParserConstants conformance: hierarchy and declared members via reflection.
 * @run main ExpressionParserConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExpressionParserConstantsTest {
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
        Class<?> c = load("com.sun.tools.example.debug.expr.ExpressionParserConstants");
        check(c.getName().equals("com.sun.tools.example.debug.expr.ExpressionParserConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSTRACT"), "declares field ABSTRACT");
        check(fs.contains("ANDASSIGN"), "declares field ANDASSIGN");
        check(fs.contains("ASSIGN"), "declares field ASSIGN");
        check(fs.contains("BANG"), "declares field BANG");
        check(fs.contains("BIT_AND"), "declares field BIT_AND");
        check(fs.contains("BIT_OR"), "declares field BIT_OR");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BREAK"), "declares field BREAK");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CASE"), "declares field CASE");
        check(fs.contains("CATCH"), "declares field CATCH");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("CHARACTER_LITERAL"), "declares field CHARACTER_LITERAL");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("COLON"), "declares field COLON");
        check(fs.contains("COMMA"), "declares field COMMA");
        check(fs.contains("CONST"), "declares field CONST");
        check(fs.contains("CONTINUE"), "declares field CONTINUE");
        check(fs.contains("DECIMAL_LITERAL"), "declares field DECIMAL_LITERAL");
        check(fs.contains("DECR"), "declares field DECR");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DIGIT"), "declares field DIGIT");
        check(fs.contains("DO"), "declares field DO");
        check(fs.contains("DOT"), "declares field DOT");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("ELSE"), "declares field ELSE");
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("EQ"), "declares field EQ");
        check(fs.contains("EXPONENT"), "declares field EXPONENT");
        check(fs.contains("EXTENDS"), "declares field EXTENDS");
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("FINAL"), "declares field FINAL");
        check(fs.contains("FINALLY"), "declares field FINALLY");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("FLOATING_POINT_LITERAL"), "declares field FLOATING_POINT_LITERAL");
        check(fs.contains("FOR"), "declares field FOR");
        check(fs.contains("FORMAL_COMMENT"), "declares field FORMAL_COMMENT");
        check(fs.contains("GE"), "declares field GE");
        check(fs.contains("GOTO"), "declares field GOTO");
        check(fs.contains("GT"), "declares field GT");
        check(fs.contains("HEX_LITERAL"), "declares field HEX_LITERAL");
        check(fs.contains("HOOK"), "declares field HOOK");
        check(fs.contains("IDENTIFIER"), "declares field IDENTIFIER");
        check(fs.contains("IF"), "declares field IF");
        check(fs.contains("IMPLEMENTS"), "declares field IMPLEMENTS");
        check(fs.contains("IMPORT"), "declares field IMPORT");
        check(fs.contains("INCR"), "declares field INCR");
        check(fs.contains("INSTANCEOF"), "declares field INSTANCEOF");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("INTEGER_LITERAL"), "declares field INTEGER_LITERAL");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("LBRACE"), "declares field LBRACE");
        check(fs.contains("LBRACKET"), "declares field LBRACKET");
        check(fs.contains("LE"), "declares field LE");
        check(fs.contains("LETTER"), "declares field LETTER");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("LPAREN"), "declares field LPAREN");
        check(fs.contains("LSHIFT"), "declares field LSHIFT");
        check(fs.contains("LSHIFTASSIGN"), "declares field LSHIFTASSIGN");
        check(fs.contains("LT"), "declares field LT");
        check(fs.contains("MINUS"), "declares field MINUS");
        check(fs.contains("MINUSASSIGN"), "declares field MINUSASSIGN");
        check(fs.contains("MULTI_LINE_COMMENT"), "declares field MULTI_LINE_COMMENT");
        check(fs.contains("NATIVE"), "declares field NATIVE");
        check(fs.contains("NE"), "declares field NE");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("OCTAL_LITERAL"), "declares field OCTAL_LITERAL");
        check(fs.contains("ORASSIGN"), "declares field ORASSIGN");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PLUS"), "declares field PLUS");
        check(fs.contains("PLUSASSIGN"), "declares field PLUSASSIGN");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("RBRACE"), "declares field RBRACE");
        check(fs.contains("RBRACKET"), "declares field RBRACKET");
        check(fs.contains("REM"), "declares field REM");
        check(fs.contains("REMASSIGN"), "declares field REMASSIGN");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("RPAREN"), "declares field RPAREN");
        check(fs.contains("RSIGNEDSHIFT"), "declares field RSIGNEDSHIFT");
        check(fs.contains("RSIGNEDSHIFTASSIGN"), "declares field RSIGNEDSHIFTASSIGN");
        check(fs.contains("RUNSIGNEDSHIFT"), "declares field RUNSIGNEDSHIFT");
        check(fs.contains("RUNSIGNEDSHIFTASSIGN"), "declares field RUNSIGNEDSHIFTASSIGN");
        check(fs.contains("SC_AND"), "declares field SC_AND");
        check(fs.contains("SC_OR"), "declares field SC_OR");
        check(fs.contains("SEMICOLON"), "declares field SEMICOLON");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("SINGLE_LINE_COMMENT"), "declares field SINGLE_LINE_COMMENT");
        check(fs.contains("SLASH"), "declares field SLASH");
        check(fs.contains("SLASHASSIGN"), "declares field SLASHASSIGN");
        check(fs.contains("STAR"), "declares field STAR");
        check(fs.contains("STARASSIGN"), "declares field STARASSIGN");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("STRING_LITERAL"), "declares field STRING_LITERAL");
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
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("VOLATILE"), "declares field VOLATILE");
        check(fs.contains("WHILE"), "declares field WHILE");
        check(fs.contains("XOR"), "declares field XOR");
        check(fs.contains("XORASSIGN"), "declares field XORASSIGN");
        check(fs.contains("_DEFAULT"), "declares field _DEFAULT");
        check(fs.contains("tokenImage"), "declares field tokenImage");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
