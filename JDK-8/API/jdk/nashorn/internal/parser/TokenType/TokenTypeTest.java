/*
 * @test
 * @summary jdk.nashorn.internal.parser.TokenType conformance: hierarchy and declared members via reflection.
 * @run main TokenTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TokenTypeTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.TokenType");
        check(c.getName().equals("jdk.nashorn.internal.parser.TokenType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getKind"), "declares getKind");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameOrType"), "declares getNameOrType");
        check(ms.contains("getNext"), "declares getNext");
        check(ms.contains("getPrecedence"), "declares getPrecedence");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("isLeftAssociative"), "declares isLeftAssociative");
        check(ms.contains("isOperator"), "declares isOperator");
        check(ms.contains("needsParens"), "declares needsParens");
        check(ms.contains("setNext"), "declares setNext");
        check(ms.contains("startsWith"), "declares startsWith");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADD"), "declares field ADD");
        check(fs.contains("AND"), "declares field AND");
        check(fs.contains("ARRAY"), "declares field ARRAY");
        check(fs.contains("ASSIGN"), "declares field ASSIGN");
        check(fs.contains("ASSIGN_ADD"), "declares field ASSIGN_ADD");
        check(fs.contains("ASSIGN_BIT_AND"), "declares field ASSIGN_BIT_AND");
        check(fs.contains("ASSIGN_BIT_OR"), "declares field ASSIGN_BIT_OR");
        check(fs.contains("ASSIGN_BIT_XOR"), "declares field ASSIGN_BIT_XOR");
        check(fs.contains("ASSIGN_DIV"), "declares field ASSIGN_DIV");
        check(fs.contains("ASSIGN_MOD"), "declares field ASSIGN_MOD");
        check(fs.contains("ASSIGN_MUL"), "declares field ASSIGN_MUL");
        check(fs.contains("ASSIGN_SAR"), "declares field ASSIGN_SAR");
        check(fs.contains("ASSIGN_SHL"), "declares field ASSIGN_SHL");
        check(fs.contains("ASSIGN_SHR"), "declares field ASSIGN_SHR");
        check(fs.contains("ASSIGN_SUB"), "declares field ASSIGN_SUB");
        check(fs.contains("BIND"), "declares field BIND");
        check(fs.contains("BIT_AND"), "declares field BIT_AND");
        check(fs.contains("BIT_NOT"), "declares field BIT_NOT");
        check(fs.contains("BIT_OR"), "declares field BIT_OR");
        check(fs.contains("BIT_XOR"), "declares field BIT_XOR");
        check(fs.contains("BREAK"), "declares field BREAK");
        check(fs.contains("CASE"), "declares field CASE");
        check(fs.contains("CATCH"), "declares field CATCH");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("COLON"), "declares field COLON");
        check(fs.contains("COMMALEFT"), "declares field COMMALEFT");
        check(fs.contains("COMMARIGHT"), "declares field COMMARIGHT");
        check(fs.contains("COMMENT"), "declares field COMMENT");
        check(fs.contains("CONST"), "declares field CONST");
        check(fs.contains("CONTINUE"), "declares field CONTINUE");
        check(fs.contains("DEBUGGER"), "declares field DEBUGGER");
        check(fs.contains("DECIMAL"), "declares field DECIMAL");
        check(fs.contains("DECPOSTFIX"), "declares field DECPOSTFIX");
        check(fs.contains("DECPREFIX"), "declares field DECPREFIX");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("DELETE"), "declares field DELETE");
        check(fs.contains("DIRECTIVE_COMMENT"), "declares field DIRECTIVE_COMMENT");
        check(fs.contains("DIV"), "declares field DIV");
        check(fs.contains("DO"), "declares field DO");
        check(fs.contains("ELSE"), "declares field ELSE");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("EOL"), "declares field EOL");
        check(fs.contains("EQ"), "declares field EQ");
        check(fs.contains("EQ_STRICT"), "declares field EQ_STRICT");
        check(fs.contains("ERROR"), "declares field ERROR");
        check(fs.contains("ESCSTRING"), "declares field ESCSTRING");
        check(fs.contains("EXECSTRING"), "declares field EXECSTRING");
        check(fs.contains("EXPORT"), "declares field EXPORT");
        check(fs.contains("EXTENDS"), "declares field EXTENDS");
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("FINALLY"), "declares field FINALLY");
        check(fs.contains("FLOATING"), "declares field FLOATING");
        check(fs.contains("FOR"), "declares field FOR");
        check(fs.contains("FUNCTION"), "declares field FUNCTION");
        check(fs.contains("GE"), "declares field GE");
        check(fs.contains("GT"), "declares field GT");
        check(fs.contains("HEXADECIMAL"), "declares field HEXADECIMAL");
        check(fs.contains("IDENT"), "declares field IDENT");
        check(fs.contains("IF"), "declares field IF");
        check(fs.contains("IMPLEMENTS"), "declares field IMPLEMENTS");
        check(fs.contains("IMPORT"), "declares field IMPORT");
        check(fs.contains("IN"), "declares field IN");
        check(fs.contains("INCPOSTFIX"), "declares field INCPOSTFIX");
        check(fs.contains("INCPREFIX"), "declares field INCPREFIX");
        check(fs.contains("INSTANCEOF"), "declares field INSTANCEOF");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("LBRACE"), "declares field LBRACE");
        check(fs.contains("LBRACKET"), "declares field LBRACKET");
        check(fs.contains("LE"), "declares field LE");
        check(fs.contains("LET"), "declares field LET");
        check(fs.contains("LPAREN"), "declares field LPAREN");
        check(fs.contains("LT"), "declares field LT");
        check(fs.contains("MOD"), "declares field MOD");
        check(fs.contains("MUL"), "declares field MUL");
        check(fs.contains("NE"), "declares field NE");
        check(fs.contains("NEW"), "declares field NEW");
        check(fs.contains("NE_STRICT"), "declares field NE_STRICT");
        check(fs.contains("NOT"), "declares field NOT");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("OBJECT"), "declares field OBJECT");
        check(fs.contains("OCTAL"), "declares field OCTAL");
        check(fs.contains("OR"), "declares field OR");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PERIOD"), "declares field PERIOD");
        check(fs.contains("PRIVATE"), "declares field PRIVATE");
        check(fs.contains("PROTECTED"), "declares field PROTECTED");
        check(fs.contains("PUBLIC"), "declares field PUBLIC");
        check(fs.contains("RBRACE"), "declares field RBRACE");
        check(fs.contains("RBRACKET"), "declares field RBRACKET");
        check(fs.contains("REGEX"), "declares field REGEX");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("RPAREN"), "declares field RPAREN");
        check(fs.contains("SAR"), "declares field SAR");
        check(fs.contains("SEMICOLON"), "declares field SEMICOLON");
        check(fs.contains("SHL"), "declares field SHL");
        check(fs.contains("SHR"), "declares field SHR");
        check(fs.contains("STATIC"), "declares field STATIC");
        check(fs.contains("STRING"), "declares field STRING");
        check(fs.contains("SUB"), "declares field SUB");
        check(fs.contains("SUPER"), "declares field SUPER");
        check(fs.contains("SWITCH"), "declares field SWITCH");
        check(fs.contains("TERNARY"), "declares field TERNARY");
        check(fs.contains("THIS"), "declares field THIS");
        check(fs.contains("THROW"), "declares field THROW");
        check(fs.contains("TRUE"), "declares field TRUE");
        check(fs.contains("TRY"), "declares field TRY");
        check(fs.contains("TYPEOF"), "declares field TYPEOF");
        check(fs.contains("VAR"), "declares field VAR");
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("WHILE"), "declares field WHILE");
        check(fs.contains("WITH"), "declares field WITH");
        check(fs.contains("XML"), "declares field XML");
        check(fs.contains("YIELD"), "declares field YIELD");
        check(fs.contains("isLeftAssociative"), "declares field isLeftAssociative");
        check(fs.contains("kind"), "declares field kind");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("precedence"), "declares field precedence");
        check(fs.contains("values"), "declares field values");
        check(hasCtor(c, "java.lang.String", "int", "jdk.nashorn.internal.parser.TokenKind", "java.lang.String"), "declares ctor(java.lang.String,int,jdk.nashorn.internal.parser.TokenKind,java.lang.String)");
        check(hasCtor(c, "java.lang.String", "int", "jdk.nashorn.internal.parser.TokenKind", "java.lang.String", "int", "boolean"), "declares ctor(java.lang.String,int,jdk.nashorn.internal.parser.TokenKind,java.lang.String,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
