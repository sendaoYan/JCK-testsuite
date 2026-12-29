/*
 * @test
 * @summary com.sun.tools.javac.comp.Flow.AssignAnalyzer conformance: hierarchy and declared members via reflection.
 * @run main AssignAnalyzerTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AssignAnalyzerTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.Flow$AssignAnalyzer");
        check(c.getName().equals("com.sun.tools.javac.comp.Flow$AssignAnalyzer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.comp.Flow$BaseAnalyzer"), "superclass com.sun.tools.javac.comp.Flow$BaseAnalyzer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addVars"), "declares addVars");
        check(ms.contains("analyzeTree"), "declares analyzeTree");
        check(ms.contains("checkInit"), "declares checkInit");
        check(ms.contains("initParam"), "declares initParam");
        check(ms.contains("isFinalUninitializedField"), "declares isFinalUninitializedField");
        check(ms.contains("isFinalUninitializedStaticField"), "declares isFinalUninitializedStaticField");
        check(ms.contains("isIdentOrThisDotIdent"), "declares isIdentOrThisDotIdent");
        check(ms.contains("letInit"), "declares letInit");
        check(ms.contains("markDead"), "declares markDead");
        check(ms.contains("merge"), "declares merge");
        check(ms.contains("newVar"), "declares newVar");
        check(ms.contains("referenced"), "declares referenced");
        check(ms.contains("resetBits"), "declares resetBits");
        check(ms.contains("scanCond"), "declares scanCond");
        check(ms.contains("scanExpr"), "declares scanExpr");
        check(ms.contains("scanExprs"), "declares scanExprs");
        check(ms.contains("split"), "declares split");
        check(ms.contains("trackable"), "declares trackable");
        check(ms.contains("uninit"), "declares uninit");
        check(ms.contains("visitAnnotatedType"), "declares visitAnnotatedType");
        check(ms.contains("visitApply"), "declares visitApply");
        check(ms.contains("visitAssert"), "declares visitAssert");
        check(ms.contains("visitAssign"), "declares visitAssign");
        check(ms.contains("visitAssignop"), "declares visitAssignop");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitBlock"), "declares visitBlock");
        check(ms.contains("visitBreak"), "declares visitBreak");
        check(ms.contains("visitClassDef"), "declares visitClassDef");
        check(ms.contains("visitConditional"), "declares visitConditional");
        check(ms.contains("visitContinue"), "declares visitContinue");
        check(ms.contains("visitDoLoop"), "declares visitDoLoop");
        check(ms.contains("visitForLoop"), "declares visitForLoop");
        check(ms.contains("visitForeachLoop"), "declares visitForeachLoop");
        check(ms.contains("visitIdent"), "declares visitIdent");
        check(ms.contains("visitIf"), "declares visitIf");
        check(ms.contains("visitLabelled"), "declares visitLabelled");
        check(ms.contains("visitLambda"), "declares visitLambda");
        check(ms.contains("visitMethodDef"), "declares visitMethodDef");
        check(ms.contains("visitNewArray"), "declares visitNewArray");
        check(ms.contains("visitNewClass"), "declares visitNewClass");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSelect"), "declares visitSelect");
        check(ms.contains("visitSwitch"), "declares visitSwitch");
        check(ms.contains("visitThrow"), "declares visitThrow");
        check(ms.contains("visitTopLevel"), "declares visitTopLevel");
        check(ms.contains("visitTry"), "declares visitTry");
        check(ms.contains("visitUnary"), "declares visitUnary");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        check(ms.contains("visitWhileLoop"), "declares visitWhileLoop");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classDef"), "declares field classDef");
        check(fs.contains("firstadr"), "declares field firstadr");
        check(fs.contains("flowKind"), "declares field flowKind");
        check(fs.contains("inits"), "declares field inits");
        check(fs.contains("initsWhenFalse"), "declares field initsWhenFalse");
        check(fs.contains("initsWhenTrue"), "declares field initsWhenTrue");
        check(fs.contains("isInitialConstructor"), "declares field isInitialConstructor");
        check(fs.contains("nextadr"), "declares field nextadr");
        check(fs.contains("returnadr"), "declares field returnadr");
        check(fs.contains("startPos"), "declares field startPos");
        check(fs.contains("uninits"), "declares field uninits");
        check(fs.contains("uninitsTry"), "declares field uninitsTry");
        check(fs.contains("uninitsWhenFalse"), "declares field uninitsWhenFalse");
        check(fs.contains("uninitsWhenTrue"), "declares field uninitsWhenTrue");
        check(fs.contains("unrefdResources"), "declares field unrefdResources");
        check(fs.contains("vardecls"), "declares field vardecls");
        check(hasCtor(c, "com.sun.tools.javac.comp.Flow"), "declares ctor(com.sun.tools.javac.comp.Flow)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
