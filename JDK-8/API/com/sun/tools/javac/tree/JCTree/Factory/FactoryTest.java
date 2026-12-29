/*
 * @test
 * @summary com.sun.tools.javac.tree.JCTree.Factory conformance: hierarchy and declared members via reflection.
 * @run main FactoryTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FactoryTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.JCTree$Factory");
        check(c.getName().equals("com.sun.tools.javac.tree.JCTree$Factory"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("Annotation"), "declares Annotation");
        check(ms.contains("Apply"), "declares Apply");
        check(ms.contains("Assert"), "declares Assert");
        check(ms.contains("Assign"), "declares Assign");
        check(ms.contains("Assignop"), "declares Assignop");
        check(ms.contains("Binary"), "declares Binary");
        check(ms.contains("Block"), "declares Block");
        check(ms.contains("Break"), "declares Break");
        check(ms.contains("Case"), "declares Case");
        check(ms.contains("Catch"), "declares Catch");
        check(ms.contains("ClassDef"), "declares ClassDef");
        check(ms.contains("Conditional"), "declares Conditional");
        check(ms.contains("Continue"), "declares Continue");
        check(ms.contains("DoLoop"), "declares DoLoop");
        check(ms.contains("Erroneous"), "declares Erroneous");
        check(ms.contains("Exec"), "declares Exec");
        check(ms.contains("ForLoop"), "declares ForLoop");
        check(ms.contains("ForeachLoop"), "declares ForeachLoop");
        check(ms.contains("Ident"), "declares Ident");
        check(ms.contains("If"), "declares If");
        check(ms.contains("Import"), "declares Import");
        check(ms.contains("Indexed"), "declares Indexed");
        check(ms.contains("Labelled"), "declares Labelled");
        check(ms.contains("LetExpr"), "declares LetExpr");
        check(ms.contains("Literal"), "declares Literal");
        check(ms.contains("MethodDef"), "declares MethodDef");
        check(ms.contains("Modifiers"), "declares Modifiers");
        check(ms.contains("NewArray"), "declares NewArray");
        check(ms.contains("NewClass"), "declares NewClass");
        check(ms.contains("Parens"), "declares Parens");
        check(ms.contains("Return"), "declares Return");
        check(ms.contains("Select"), "declares Select");
        check(ms.contains("Skip"), "declares Skip");
        check(ms.contains("Switch"), "declares Switch");
        check(ms.contains("Synchronized"), "declares Synchronized");
        check(ms.contains("Throw"), "declares Throw");
        check(ms.contains("TopLevel"), "declares TopLevel");
        check(ms.contains("Try"), "declares Try");
        check(ms.contains("TypeApply"), "declares TypeApply");
        check(ms.contains("TypeArray"), "declares TypeArray");
        check(ms.contains("TypeBoundKind"), "declares TypeBoundKind");
        check(ms.contains("TypeCast"), "declares TypeCast");
        check(ms.contains("TypeIdent"), "declares TypeIdent");
        check(ms.contains("TypeParameter"), "declares TypeParameter");
        check(ms.contains("TypeTest"), "declares TypeTest");
        check(ms.contains("Unary"), "declares Unary");
        check(ms.contains("VarDef"), "declares VarDef");
        check(ms.contains("WhileLoop"), "declares WhileLoop");
        check(ms.contains("Wildcard"), "declares Wildcard");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
