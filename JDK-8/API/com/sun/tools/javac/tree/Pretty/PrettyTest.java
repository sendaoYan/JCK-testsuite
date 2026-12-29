/*
 * @test
 * @summary com.sun.tools.javac.tree.Pretty conformance: hierarchy and declared members via reflection.
 * @run main PrettyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PrettyTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.Pretty");
        check(c.getName().equals("com.sun.tools.javac.tree.Pretty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$Visitor"), "superclass com.sun.tools.javac.tree.JCTree$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("align"), "declares align");
        check(ms.contains("close"), "declares close");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("isEnumerator"), "declares isEnumerator");
        check(ms.contains("isUsed"), "declares isUsed");
        check(ms.contains("lineEndPos"), "declares lineEndPos");
        check(ms.contains("open"), "declares open");
        check(ms.contains("operatorName"), "declares operatorName");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printAnnotations"), "declares printAnnotations");
        check(ms.contains("printBaseElementType"), "declares printBaseElementType");
        check(ms.contains("printBlock"), "declares printBlock");
        check(ms.contains("printBrackets"), "declares printBrackets");
        check(ms.contains("printDocComment"), "declares printDocComment");
        check(ms.contains("printEnumBody"), "declares printEnumBody");
        check(ms.contains("printExpr"), "declares printExpr");
        check(ms.contains("printExprs"), "declares printExprs");
        check(ms.contains("printFlags"), "declares printFlags");
        check(ms.contains("printStat"), "declares printStat");
        check(ms.contains("printStats"), "declares printStats");
        check(ms.contains("printTypeAnnotations"), "declares printTypeAnnotations");
        check(ms.contains("printTypeParameters"), "declares printTypeParameters");
        check(ms.contains("printUnit"), "declares printUnit");
        check(ms.contains("println"), "declares println");
        check(ms.contains("toSimpleString"), "declares toSimpleString");
        check(ms.contains("undent"), "declares undent");
        check(ms.contains("visitAnnotatedType"), "declares visitAnnotatedType");
        check(ms.contains("visitAnnotation"), "declares visitAnnotation");
        check(ms.contains("visitApply"), "declares visitApply");
        check(ms.contains("visitAssert"), "declares visitAssert");
        check(ms.contains("visitAssign"), "declares visitAssign");
        check(ms.contains("visitAssignop"), "declares visitAssignop");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitBlock"), "declares visitBlock");
        check(ms.contains("visitBreak"), "declares visitBreak");
        check(ms.contains("visitCase"), "declares visitCase");
        check(ms.contains("visitCatch"), "declares visitCatch");
        check(ms.contains("visitClassDef"), "declares visitClassDef");
        check(ms.contains("visitConditional"), "declares visitConditional");
        check(ms.contains("visitContinue"), "declares visitContinue");
        check(ms.contains("visitDoLoop"), "declares visitDoLoop");
        check(ms.contains("visitErroneous"), "declares visitErroneous");
        check(ms.contains("visitExec"), "declares visitExec");
        check(ms.contains("visitForLoop"), "declares visitForLoop");
        check(ms.contains("visitForeachLoop"), "declares visitForeachLoop");
        check(ms.contains("visitIdent"), "declares visitIdent");
        check(ms.contains("visitIf"), "declares visitIf");
        check(ms.contains("visitImport"), "declares visitImport");
        check(ms.contains("visitIndexed"), "declares visitIndexed");
        check(ms.contains("visitLabelled"), "declares visitLabelled");
        check(ms.contains("visitLambda"), "declares visitLambda");
        check(ms.contains("visitLetExpr"), "declares visitLetExpr");
        check(ms.contains("visitLiteral"), "declares visitLiteral");
        check(ms.contains("visitMethodDef"), "declares visitMethodDef");
        check(ms.contains("visitModifiers"), "declares visitModifiers");
        check(ms.contains("visitNewArray"), "declares visitNewArray");
        check(ms.contains("visitNewClass"), "declares visitNewClass");
        check(ms.contains("visitParens"), "declares visitParens");
        check(ms.contains("visitReference"), "declares visitReference");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSelect"), "declares visitSelect");
        check(ms.contains("visitSkip"), "declares visitSkip");
        check(ms.contains("visitSwitch"), "declares visitSwitch");
        check(ms.contains("visitSynchronized"), "declares visitSynchronized");
        check(ms.contains("visitThrow"), "declares visitThrow");
        check(ms.contains("visitTopLevel"), "declares visitTopLevel");
        check(ms.contains("visitTree"), "declares visitTree");
        check(ms.contains("visitTry"), "declares visitTry");
        check(ms.contains("visitTypeApply"), "declares visitTypeApply");
        check(ms.contains("visitTypeArray"), "declares visitTypeArray");
        check(ms.contains("visitTypeBoundKind"), "declares visitTypeBoundKind");
        check(ms.contains("visitTypeCast"), "declares visitTypeCast");
        check(ms.contains("visitTypeIdent"), "declares visitTypeIdent");
        check(ms.contains("visitTypeIntersection"), "declares visitTypeIntersection");
        check(ms.contains("visitTypeParameter"), "declares visitTypeParameter");
        check(ms.contains("visitTypeTest"), "declares visitTypeTest");
        check(ms.contains("visitTypeUnion"), "declares visitTypeUnion");
        check(ms.contains("visitUnary"), "declares visitUnary");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        check(ms.contains("visitWhileLoop"), "declares visitWhileLoop");
        check(ms.contains("visitWildcard"), "declares visitWildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PREFERRED_LENGTH"), "declares field PREFERRED_LENGTH");
        check(fs.contains("docComments"), "declares field docComments");
        check(fs.contains("enclClassName"), "declares field enclClassName");
        check(fs.contains("lineSep"), "declares field lineSep");
        check(fs.contains("lmargin"), "declares field lmargin");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("prec"), "declares field prec");
        check(fs.contains("sourceOutput"), "declares field sourceOutput");
        check(fs.contains("trimSequence"), "declares field trimSequence");
        check(fs.contains("width"), "declares field width");
        check(hasCtor(c, "java.io.Writer", "boolean"), "declares ctor(java.io.Writer,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
