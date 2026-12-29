/*
 * @test
 * @summary sun.tools.java.Parser conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.tools.java.Parser");
        check(c.getName().equals("sun.tools.java.Parser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.Scanner"), "superclass sun.tools.java.Scanner");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        check(in.contains("sun.tools.java.ParserActions"), "implements sun.tools.java.ParserActions");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addArgument"), "declares addArgument");
        check(ms.contains("beginClass"), "declares beginClass");
        check(ms.contains("defineField"), "declares defineField");
        check(ms.contains("endClass"), "declares endClass");
        check(ms.contains("expect"), "declares expect");
        check(ms.contains("exprArgs"), "declares exprArgs");
        check(ms.contains("getCurrentClass"), "declares getCurrentClass");
        check(ms.contains("importClass"), "declares importClass");
        check(ms.contains("importPackage"), "declares importPackage");
        check(ms.contains("match"), "declares match");
        check(ms.contains("packageDeclaration"), "declares packageDeclaration");
        check(ms.contains("parseArrayBrackets"), "declares parseArrayBrackets");
        check(ms.contains("parseBinaryExpression"), "declares parseBinaryExpression");
        check(ms.contains("parseBlockStatement"), "declares parseBlockStatement");
        check(ms.contains("parseClass"), "declares parseClass");
        check(ms.contains("parseClassBody"), "declares parseClassBody");
        check(ms.contains("parseDeclaration"), "declares parseDeclaration");
        check(ms.contains("parseExpression"), "declares parseExpression");
        check(ms.contains("parseField"), "declares parseField");
        check(ms.contains("parseFile"), "declares parseFile");
        check(ms.contains("parseIdentifier"), "declares parseIdentifier");
        check(ms.contains("parseInheritance"), "declares parseInheritance");
        check(ms.contains("parseLocalClass"), "declares parseLocalClass");
        check(ms.contains("parseMethodExpression"), "declares parseMethodExpression");
        check(ms.contains("parseModifiers"), "declares parseModifiers");
        check(ms.contains("parseName"), "declares parseName");
        check(ms.contains("parseNamedClass"), "declares parseNamedClass");
        check(ms.contains("parseNewInstanceExpression"), "declares parseNewInstanceExpression");
        check(ms.contains("parseStatement"), "declares parseStatement");
        check(ms.contains("parseTerm"), "declares parseTerm");
        check(ms.contains("parseType"), "declares parseType");
        check(ms.contains("parseTypeExpression"), "declares parseTypeExpression");
        check(ms.contains("recoverField"), "declares recoverField");
        check(ms.contains("recoverFile"), "declares recoverFile");
        check(ms.contains("recoverStatement"), "declares recoverStatement");
        check(ms.contains("scan"), "declares scan");
        check(ms.contains("statArgs"), "declares statArgs");
        check(ms.contains("topLevelExpression"), "declares topLevelExpression");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FPstate"), "declares field FPstate");
        check(fs.contains("aCount"), "declares field aCount");
        check(fs.contains("aNames"), "declares field aNames");
        check(fs.contains("aTypes"), "declares field aTypes");
        check(fs.contains("actions"), "declares field actions");
        check(fs.contains("argIndex"), "declares field argIndex");
        check(fs.contains("args"), "declares field args");
        check(fs.contains("curClass"), "declares field curClass");
        check(fs.contains("scanner"), "declares field scanner");
        check(hasCtor(c, "sun.tools.java.Environment", "java.io.InputStream"), "declares ctor(sun.tools.java.Environment,java.io.InputStream)");
        check(hasCtor(c, "sun.tools.java.Scanner"), "declares ctor(sun.tools.java.Scanner)");
        check(hasCtor(c, "sun.tools.java.Scanner", "sun.tools.java.ParserActions"), "declares ctor(sun.tools.java.Scanner,sun.tools.java.ParserActions)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
