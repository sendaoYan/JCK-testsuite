/*
 * @test
 * @summary sun.tools.jstat.Parser conformance: hierarchy and declared members via reflection.
 * @run main ParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParserTest {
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
        Class<?> c = load("sun.tools.jstat.Parser");
        check(c.getName().equals("sun.tools.jstat.Parser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addExpression"), "declares addExpression");
        check(ms.contains("alignStmt"), "declares alignStmt");
        check(ms.contains("dataStmt"), "declares dataStmt");
        check(ms.contains("expression"), "declares expression");
        check(ms.contains("formatStmt"), "declares formatStmt");
        check(ms.contains("getOptionFormat"), "declares getOptionFormat");
        check(ms.contains("headerStmt"), "declares headerStmt");
        check(ms.contains("isInfixOperator"), "declares isInfixOperator");
        check(ms.contains("isReservedWord"), "declares isReservedWord");
        check(ms.contains("log"), "declares log");
        check(ms.contains("match"), "declares match");
        check(ms.contains("matchID"), "declares matchID");
        check(ms.contains("matchNumber"), "declares matchNumber");
        check(ms.contains("matchOne"), "declares matchOne");
        check(ms.contains("matchQuotedString"), "declares matchQuotedString");
        check(ms.contains("multExpression"), "declares multExpression");
        check(ms.contains("nextToken"), "declares nextToken");
        check(ms.contains("optionList"), "declares optionList");
        check(ms.contains("optionStmt"), "declares optionStmt");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseOptions"), "declares parseOptions");
        check(ms.contains("primary"), "declares primary");
        check(ms.contains("pushBack"), "declares pushBack");
        check(ms.contains("scaleStmt"), "declares scaleStmt");
        check(ms.contains("statementList"), "declares statementList");
        check(ms.contains("unary"), "declares unary");
        check(ms.contains("widthStmt"), "declares widthStmt");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ALIGN"), "declares field ALIGN");
        check(fs.contains("CLOSEBLOCK"), "declares field CLOSEBLOCK");
        check(fs.contains("CLOSEPAREN"), "declares field CLOSEPAREN");
        check(fs.contains("COLUMN"), "declares field COLUMN");
        check(fs.contains("DATA"), "declares field DATA");
        check(fs.contains("DOUBLEQUOTE"), "declares field DOUBLEQUOTE");
        check(fs.contains("FORMAT"), "declares field FORMAT");
        check(fs.contains("HEADER"), "declares field HEADER");
        check(fs.contains("OPENBLOCK"), "declares field OPENBLOCK");
        check(fs.contains("OPENPAREN"), "declares field OPENPAREN");
        check(fs.contains("OPERATOR_DIVIDE"), "declares field OPERATOR_DIVIDE");
        check(fs.contains("OPERATOR_MINUS"), "declares field OPERATOR_MINUS");
        check(fs.contains("OPERATOR_MULTIPLY"), "declares field OPERATOR_MULTIPLY");
        check(fs.contains("OPERATOR_PLUS"), "declares field OPERATOR_PLUS");
        check(fs.contains("OPTION"), "declares field OPTION");
        check(fs.contains("PERCENT_CHAR"), "declares field PERCENT_CHAR");
        check(fs.contains("SCALE"), "declares field SCALE");
        check(fs.contains("START"), "declares field START");
        check(fs.contains("WIDTH"), "declares field WIDTH");
        check(fs.contains("alignKeyWords"), "declares field alignKeyWords");
        check(fs.contains("columnCount"), "declares field columnCount");
        check(fs.contains("delimiters"), "declares field delimiters");
        check(fs.contains("filename"), "declares field filename");
        check(fs.contains("infixOps"), "declares field infixOps");
        check(fs.contains("ldebug"), "declares field ldebug");
        check(fs.contains("lookahead"), "declares field lookahead");
        check(fs.contains("optionFormat"), "declares field optionFormat");
        check(fs.contains("otherKeyWords"), "declares field otherKeyWords");
        check(fs.contains("pdebug"), "declares field pdebug");
        check(fs.contains("previous"), "declares field previous");
        check(fs.contains("reservedWords"), "declares field reservedWords");
        check(fs.contains("scaleKeyWords"), "declares field scaleKeyWords");
        check(fs.contains("st"), "declares field st");
        check(hasCtor(c, "java.io.Reader"), "declares ctor(java.io.Reader)");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
