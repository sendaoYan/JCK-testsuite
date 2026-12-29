/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.Tag conformance: hierarchy and declared members via reflection.
 * @run main TagTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TagTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$Tag");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$Tag"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getNumberOfOperators"), "declares getNumberOfOperators");
        check(ms.contains("isAssignop"), "declares isAssignop");
        check(ms.contains("isIncOrDecUnaryOp"), "declares isIncOrDecUnaryOp");
        check(ms.contains("isPostUnaryOp"), "declares isPostUnaryOp");
        check(ms.contains("noAssignOp"), "declares noAssignOp");
        check(ms.contains("operatorIndex"), "declares operatorIndex");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AND"), "declares field AND");
        check(fs.contains("ANNOTATED_TYPE"), "declares field ANNOTATED_TYPE");
        check(fs.contains("ANNOTATION"), "declares field ANNOTATION");
        check(fs.contains("APPLY"), "declares field APPLY");
        check(fs.contains("ASSERT"), "declares field ASSERT");
        check(fs.contains("ASSIGN"), "declares field ASSIGN");
        check(fs.contains("BITAND"), "declares field BITAND");
        check(fs.contains("BITAND_ASG"), "declares field BITAND_ASG");
        check(fs.contains("BITOR"), "declares field BITOR");
        check(fs.contains("BITOR_ASG"), "declares field BITOR_ASG");
        check(fs.contains("BITXOR"), "declares field BITXOR");
        check(fs.contains("BITXOR_ASG"), "declares field BITXOR_ASG");
        check(fs.contains("BLOCK"), "declares field BLOCK");
        check(fs.contains("BREAK"), "declares field BREAK");
        check(fs.contains("CASE"), "declares field CASE");
        check(fs.contains("CATCH"), "declares field CATCH");
        check(fs.contains("CLASSDEF"), "declares field CLASSDEF");
        check(fs.contains("COMPL"), "declares field COMPL");
        check(fs.contains("CONDEXPR"), "declares field CONDEXPR");
        check(fs.contains("CONTINUE"), "declares field CONTINUE");
        check(fs.contains("DIV"), "declares field DIV");
        check(fs.contains("DIV_ASG"), "declares field DIV_ASG");
        check(fs.contains("DOLOOP"), "declares field DOLOOP");
        check(fs.contains("EQ"), "declares field EQ");
        check(fs.contains("ERRONEOUS"), "declares field ERRONEOUS");
        check(fs.contains("EXEC"), "declares field EXEC");
        check(fs.contains("FOREACHLOOP"), "declares field FOREACHLOOP");
        check(fs.contains("FORLOOP"), "declares field FORLOOP");
        check(fs.contains("GE"), "declares field GE");
        check(fs.contains("GT"), "declares field GT");
        check(fs.contains("IDENT"), "declares field IDENT");
        check(fs.contains("IF"), "declares field IF");
        check(fs.contains("IMPORT"), "declares field IMPORT");
        check(fs.contains("INDEXED"), "declares field INDEXED");
        check(fs.contains("LABELLED"), "declares field LABELLED");
        check(fs.contains("LAMBDA"), "declares field LAMBDA");
        check(fs.contains("LE"), "declares field LE");
        check(fs.contains("LETEXPR"), "declares field LETEXPR");
        check(fs.contains("LITERAL"), "declares field LITERAL");
        check(fs.contains("LT"), "declares field LT");
        check(fs.contains("METHODDEF"), "declares field METHODDEF");
        check(fs.contains("MINUS"), "declares field MINUS");
        check(fs.contains("MINUS_ASG"), "declares field MINUS_ASG");
        check(fs.contains("MOD"), "declares field MOD");
        check(fs.contains("MODIFIERS"), "declares field MODIFIERS");
        check(fs.contains("MOD_ASG"), "declares field MOD_ASG");
        check(fs.contains("MUL"), "declares field MUL");
        check(fs.contains("MUL_ASG"), "declares field MUL_ASG");
        check(fs.contains("NE"), "declares field NE");
        check(fs.contains("NEG"), "declares field NEG");
        check(fs.contains("NEWARRAY"), "declares field NEWARRAY");
        check(fs.contains("NEWCLASS"), "declares field NEWCLASS");
        check(fs.contains("NOT"), "declares field NOT");
        check(fs.contains("NO_TAG"), "declares field NO_TAG");
        check(fs.contains("NULLCHK"), "declares field NULLCHK");
        check(fs.contains("OR"), "declares field OR");
        check(fs.contains("PARENS"), "declares field PARENS");
        check(fs.contains("PLUS"), "declares field PLUS");
        check(fs.contains("PLUS_ASG"), "declares field PLUS_ASG");
        check(fs.contains("POS"), "declares field POS");
        check(fs.contains("POSTDEC"), "declares field POSTDEC");
        check(fs.contains("POSTINC"), "declares field POSTINC");
        check(fs.contains("PREDEC"), "declares field PREDEC");
        check(fs.contains("PREINC"), "declares field PREINC");
        check(fs.contains("REFERENCE"), "declares field REFERENCE");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("SELECT"), "declares field SELECT");
        check(fs.contains("SKIP"), "declares field SKIP");
        check(fs.contains("SL"), "declares field SL");
        check(fs.contains("SL_ASG"), "declares field SL_ASG");
        check(fs.contains("SR"), "declares field SR");
        check(fs.contains("SR_ASG"), "declares field SR_ASG");
        check(fs.contains("SWITCH"), "declares field SWITCH");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("THROW"), "declares field THROW");
        check(fs.contains("TOPLEVEL"), "declares field TOPLEVEL");
        check(fs.contains("TRY"), "declares field TRY");
        check(fs.contains("TYPEAPPLY"), "declares field TYPEAPPLY");
        check(fs.contains("TYPEARRAY"), "declares field TYPEARRAY");
        check(fs.contains("TYPEBOUNDKIND"), "declares field TYPEBOUNDKIND");
        check(fs.contains("TYPECAST"), "declares field TYPECAST");
        check(fs.contains("TYPEIDENT"), "declares field TYPEIDENT");
        check(fs.contains("TYPEINTERSECTION"), "declares field TYPEINTERSECTION");
        check(fs.contains("TYPEPARAMETER"), "declares field TYPEPARAMETER");
        check(fs.contains("TYPETEST"), "declares field TYPETEST");
        check(fs.contains("TYPEUNION"), "declares field TYPEUNION");
        check(fs.contains("TYPE_ANNOTATION"), "declares field TYPE_ANNOTATION");
        check(fs.contains("USR"), "declares field USR");
        check(fs.contains("USR_ASG"), "declares field USR_ASG");
        check(fs.contains("VARDEF"), "declares field VARDEF");
        check(fs.contains("WHILELOOP"), "declares field WHILELOOP");
        check(fs.contains("WILDCARD"), "declares field WILDCARD");
        check(fs.contains("noAssignTag"), "declares field noAssignTag");
        check(fs.contains("numberOfOperators"), "declares field numberOfOperators");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "com.sun.tools.javac.tree.JCTree$Tag"), "declares ctor(java.lang.String,int,com.sun.tools.javac.tree.JCTree$Tag)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
