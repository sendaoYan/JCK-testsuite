/*
 * @test
 * @summary com.sun.tools.javac.comp.TransTypes conformance: hierarchy and declared members via reflection.
 * @run main TransTypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TransTypesTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.TransTypes");
        check(c.getName().equals("com.sun.tools.javac.comp.TransTypes"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.TreeTranslator"), "superclass com.sun.tools.javac.tree.TreeTranslator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBridge"), "declares addBridge");
        check(ms.contains("addBridgeIfNeeded"), "declares addBridgeIfNeeded");
        check(ms.contains("addBridges"), "declares addBridges");
        check(ms.contains("addOverrideBridges"), "declares addOverrideBridges");
        check(ms.contains("addOverrideBridgesIfNeeded"), "declares addOverrideBridgesIfNeeded");
        check(ms.contains("boundsRestricted"), "declares boundsRestricted");
        check(ms.contains("cast"), "declares cast");
        check(ms.contains("coerce"), "declares coerce");
        check(ms.contains("createBridgeParams"), "declares createBridgeParams");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isBridgeNeeded"), "declares isBridgeNeeded");
        check(ms.contains("isSameMemberWhenErased"), "declares isSameMemberWhenErased");
        check(ms.contains("retype"), "declares retype");
        check(ms.contains("translate"), "declares translate");
        check(ms.contains("translateArgs"), "declares translateArgs");
        check(ms.contains("translateClass"), "declares translateClass");
        check(ms.contains("translateTopLevelClass"), "declares translateTopLevelClass");
        check(ms.contains("visitAnnotation"), "declares visitAnnotation");
        check(ms.contains("visitApply"), "declares visitApply");
        check(ms.contains("visitAssert"), "declares visitAssert");
        check(ms.contains("visitAssign"), "declares visitAssign");
        check(ms.contains("visitAssignop"), "declares visitAssignop");
        check(ms.contains("visitBinary"), "declares visitBinary");
        check(ms.contains("visitCase"), "declares visitCase");
        check(ms.contains("visitClassDef"), "declares visitClassDef");
        check(ms.contains("visitConditional"), "declares visitConditional");
        check(ms.contains("visitDoLoop"), "declares visitDoLoop");
        check(ms.contains("visitExec"), "declares visitExec");
        check(ms.contains("visitForLoop"), "declares visitForLoop");
        check(ms.contains("visitForeachLoop"), "declares visitForeachLoop");
        check(ms.contains("visitIdent"), "declares visitIdent");
        check(ms.contains("visitIf"), "declares visitIf");
        check(ms.contains("visitIndexed"), "declares visitIndexed");
        check(ms.contains("visitLambda"), "declares visitLambda");
        check(ms.contains("visitMethodDef"), "declares visitMethodDef");
        check(ms.contains("visitNewArray"), "declares visitNewArray");
        check(ms.contains("visitNewClass"), "declares visitNewClass");
        check(ms.contains("visitParens"), "declares visitParens");
        check(ms.contains("visitReference"), "declares visitReference");
        check(ms.contains("visitReturn"), "declares visitReturn");
        check(ms.contains("visitSelect"), "declares visitSelect");
        check(ms.contains("visitSwitch"), "declares visitSwitch");
        check(ms.contains("visitSynchronized"), "declares visitSynchronized");
        check(ms.contains("visitThrow"), "declares visitThrow");
        check(ms.contains("visitTry"), "declares visitTry");
        check(ms.contains("visitTypeApply"), "declares visitTypeApply");
        check(ms.contains("visitTypeArray"), "declares visitTypeArray");
        check(ms.contains("visitTypeCast"), "declares visitTypeCast");
        check(ms.contains("visitTypeIntersection"), "declares visitTypeIntersection");
        check(ms.contains("visitTypeTest"), "declares visitTypeTest");
        check(ms.contains("visitUnary"), "declares visitUnary");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        check(ms.contains("visitWhileLoop"), "declares visitWhileLoop");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addBridges"), "declares field addBridges");
        check(fs.contains("allowEnums"), "declares field allowEnums");
        check(fs.contains("allowInterfaceBridges"), "declares field allowInterfaceBridges");
        check(fs.contains("compileStates"), "declares field compileStates");
        check(fs.contains("currentMethod"), "declares field currentMethod");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("overridden"), "declares field overridden");
        check(fs.contains("overrideBridgeFilter"), "declares field overrideBridgeFilter");
        check(fs.contains("pt"), "declares field pt");
        check(fs.contains("resolve"), "declares field resolve");
        check(fs.contains("statePreviousToFlowAssertMsg"), "declares field statePreviousToFlowAssertMsg");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("transTypesKey"), "declares field transTypesKey");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
