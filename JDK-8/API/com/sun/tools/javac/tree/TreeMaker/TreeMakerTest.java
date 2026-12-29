/*
 * @test
 * @summary com.sun.tools.javac.tree.TreeMaker conformance: hierarchy and declared members via reflection.
 * @run main TreeMakerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TreeMakerTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.TreeMaker");
        check(c.getName().equals("com.sun.tools.javac.tree.TreeMaker"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.tree.JCTree$Factory"), "implements com.sun.tools.javac.tree.JCTree$Factory");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("AnnotatedType"), "declares AnnotatedType");
        check(ms.contains("Annotation"), "declares Annotation");
        check(ms.contains("Annotations"), "declares Annotations");
        check(ms.contains("AnonymousClassDef"), "declares AnonymousClassDef");
        check(ms.contains("App"), "declares App");
        check(ms.contains("Apply"), "declares Apply");
        check(ms.contains("Assert"), "declares Assert");
        check(ms.contains("Assign"), "declares Assign");
        check(ms.contains("Assignment"), "declares Assignment");
        check(ms.contains("Assignop"), "declares Assignop");
        check(ms.contains("Binary"), "declares Binary");
        check(ms.contains("Block"), "declares Block");
        check(ms.contains("Break"), "declares Break");
        check(ms.contains("Call"), "declares Call");
        check(ms.contains("Case"), "declares Case");
        check(ms.contains("Catch"), "declares Catch");
        check(ms.contains("ClassDef"), "declares ClassDef");
        check(ms.contains("ClassLiteral"), "declares ClassLiteral");
        check(ms.contains("Conditional"), "declares Conditional");
        check(ms.contains("Continue"), "declares Continue");
        check(ms.contains("Create"), "declares Create");
        check(ms.contains("DoLoop"), "declares DoLoop");
        check(ms.contains("Erroneous"), "declares Erroneous");
        check(ms.contains("Exec"), "declares Exec");
        check(ms.contains("ForLoop"), "declares ForLoop");
        check(ms.contains("ForeachLoop"), "declares ForeachLoop");
        check(ms.contains("Ident"), "declares Ident");
        check(ms.contains("Idents"), "declares Idents");
        check(ms.contains("If"), "declares If");
        check(ms.contains("Import"), "declares Import");
        check(ms.contains("Indexed"), "declares Indexed");
        check(ms.contains("Labelled"), "declares Labelled");
        check(ms.contains("Lambda"), "declares Lambda");
        check(ms.contains("LetExpr"), "declares LetExpr");
        check(ms.contains("Literal"), "declares Literal");
        check(ms.contains("MethodDef"), "declares MethodDef");
        check(ms.contains("Modifiers"), "declares Modifiers");
        check(ms.contains("NewArray"), "declares NewArray");
        check(ms.contains("NewClass"), "declares NewClass");
        check(ms.contains("Param"), "declares Param");
        check(ms.contains("Params"), "declares Params");
        check(ms.contains("Parens"), "declares Parens");
        check(ms.contains("QualIdent"), "declares QualIdent");
        check(ms.contains("QualThis"), "declares QualThis");
        check(ms.contains("ReceiverVarDef"), "declares ReceiverVarDef");
        check(ms.contains("Reference"), "declares Reference");
        check(ms.contains("Return"), "declares Return");
        check(ms.contains("Select"), "declares Select");
        check(ms.contains("Skip"), "declares Skip");
        check(ms.contains("Super"), "declares Super");
        check(ms.contains("Switch"), "declares Switch");
        check(ms.contains("Synchronized"), "declares Synchronized");
        check(ms.contains("This"), "declares This");
        check(ms.contains("Throw"), "declares Throw");
        check(ms.contains("TopLevel"), "declares TopLevel");
        check(ms.contains("Try"), "declares Try");
        check(ms.contains("Type"), "declares Type");
        check(ms.contains("TypeAnnotation"), "declares TypeAnnotation");
        check(ms.contains("TypeApply"), "declares TypeApply");
        check(ms.contains("TypeArray"), "declares TypeArray");
        check(ms.contains("TypeBoundKind"), "declares TypeBoundKind");
        check(ms.contains("TypeCast"), "declares TypeCast");
        check(ms.contains("TypeIdent"), "declares TypeIdent");
        check(ms.contains("TypeIntersection"), "declares TypeIntersection");
        check(ms.contains("TypeParam"), "declares TypeParam");
        check(ms.contains("TypeParameter"), "declares TypeParameter");
        check(ms.contains("TypeParams"), "declares TypeParams");
        check(ms.contains("TypeTest"), "declares TypeTest");
        check(ms.contains("TypeUnion"), "declares TypeUnion");
        check(ms.contains("Types"), "declares Types");
        check(ms.contains("Unary"), "declares Unary");
        check(ms.contains("VarDef"), "declares VarDef");
        check(ms.contains("WhileLoop"), "declares WhileLoop");
        check(ms.contains("Wildcard"), "declares Wildcard");
        check(ms.contains("at"), "declares at");
        check(ms.contains("forToplevel"), "declares forToplevel");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isUnqualifiable"), "declares isUnqualifiable");
        check(ms.contains("paramName"), "declares paramName");
        check(ms.contains("typaramName"), "declares typaramName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotationBuilder"), "declares field annotationBuilder");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("toplevel"), "declares field toplevel");
        check(fs.contains("treeMakerKey"), "declares field treeMakerKey");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.tree.JCTree$JCCompilationUnit", "com.sun.tools.javac.util.Names", "com.sun.tools.javac.code.Types", "com.sun.tools.javac.code.Symtab"), "declares ctor(com.sun.tools.javac.tree.JCTree$JCCompilationUnit,com.sun.tools.javac.util.Names,com.sun.tools.javac.code.Types,com.sun.tools.javac.code.Symtab)");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
