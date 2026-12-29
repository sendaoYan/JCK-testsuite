/*
 * @test
 * @summary com.sun.tools.javac.tree.TreeInfo conformance: hierarchy and declared members via reflection.
 * @run main TreeInfoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TreeInfoTest {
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
        Class<?> c = load("com.sun.tools.javac.tree.TreeInfo");
        check(c.getName().equals("com.sun.tools.javac.tree.TreeInfo"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("args"), "declares args");
        check(ms.contains("calledMethodName"), "declares calledMethodName");
        check(ms.contains("containsTypeAnnotation"), "declares containsTypeAnnotation");
        check(ms.contains("declarationFor"), "declares declarationFor");
        check(ms.contains("diagEndPos"), "declares diagEndPos");
        check(ms.contains("diagnosticPositionFor"), "declares diagnosticPositionFor");
        check(ms.contains("endPos"), "declares endPos");
        check(ms.contains("finalizerPos"), "declares finalizerPos");
        check(ms.contains("firstConstructorCall"), "declares firstConstructorCall");
        check(ms.contains("firstFlag"), "declares firstFlag");
        check(ms.contains("firstStatPos"), "declares firstStatPos");
        check(ms.contains("flagNames"), "declares flagNames");
        check(ms.contains("flags"), "declares flags");
        check(ms.contains("fullName"), "declares fullName");
        check(ms.contains("getCommentText"), "declares getCommentText");
        check(ms.contains("getCommentTree"), "declares getCommentTree");
        check(ms.contains("getEndPos"), "declares getEndPos");
        check(ms.contains("getStartPos"), "declares getStartPos");
        check(ms.contains("hasConstructors"), "declares hasConstructors");
        check(ms.contains("innermostType"), "declares innermostType");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isConstructor"), "declares isConstructor");
        check(ms.contains("isDeclaration"), "declares isDeclaration");
        check(ms.contains("isDiamond"), "declares isDiamond");
        check(ms.contains("isEnumInit"), "declares isEnumInit");
        check(ms.contains("isExpressionStatement"), "declares isExpressionStatement");
        check(ms.contains("isInAnnotation"), "declares isInAnnotation");
        check(ms.contains("isInitialConstructor"), "declares isInitialConstructor");
        check(ms.contains("isMultiCatch"), "declares isMultiCatch");
        check(ms.contains("isNull"), "declares isNull");
        check(ms.contains("isReceiverParam"), "declares isReceiverParam");
        check(ms.contains("isSelfCall"), "declares isSelfCall");
        check(ms.contains("isStaticSelector"), "declares isStaticSelector");
        check(ms.contains("isStaticSym"), "declares isStaticSym");
        check(ms.contains("isSuperCall"), "declares isSuperCall");
        check(ms.contains("isSyntheticInit"), "declares isSyntheticInit");
        check(ms.contains("name"), "declares name");
        check(ms.contains("nonstaticSelect"), "declares nonstaticSelect");
        check(ms.contains("opPrec"), "declares opPrec");
        check(ms.contains("operatorName"), "declares operatorName");
        check(ms.contains("pathFor"), "declares pathFor");
        check(ms.contains("positionFor"), "declares positionFor");
        check(ms.contains("referencedStatement"), "declares referencedStatement");
        check(ms.contains("scopeFor"), "declares scopeFor");
        check(ms.contains("setOpname"), "declares setOpname");
        check(ms.contains("setPolyKind"), "declares setPolyKind");
        check(ms.contains("setSymbol"), "declares setSymbol");
        check(ms.contains("setVarargsElement"), "declares setVarargsElement");
        check(ms.contains("skipParens"), "declares skipParens");
        check(ms.contains("symbol"), "declares symbol");
        check(ms.contains("symbolFor"), "declares symbolFor");
        check(ms.contains("symbolForImpl"), "declares symbolForImpl");
        check(ms.contains("tagToKind"), "declares tagToKind");
        check(ms.contains("typeIn"), "declares typeIn");
        check(ms.contains("types"), "declares types");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("addPrec"), "declares field addPrec");
        check(fs.contains("andPrec"), "declares field andPrec");
        check(fs.contains("assignPrec"), "declares field assignPrec");
        check(fs.contains("assignopPrec"), "declares field assignopPrec");
        check(fs.contains("bitandPrec"), "declares field bitandPrec");
        check(fs.contains("bitorPrec"), "declares field bitorPrec");
        check(fs.contains("bitxorPrec"), "declares field bitxorPrec");
        check(fs.contains("condPrec"), "declares field condPrec");
        check(fs.contains("eqPrec"), "declares field eqPrec");
        check(fs.contains("mulPrec"), "declares field mulPrec");
        check(fs.contains("noPrec"), "declares field noPrec");
        check(fs.contains("notExpression"), "declares field notExpression");
        check(fs.contains("opname"), "declares field opname");
        check(fs.contains("orPrec"), "declares field orPrec");
        check(fs.contains("ordPrec"), "declares field ordPrec");
        check(fs.contains("postfixPrec"), "declares field postfixPrec");
        check(fs.contains("precCount"), "declares field precCount");
        check(fs.contains("prefixPrec"), "declares field prefixPrec");
        check(fs.contains("shiftPrec"), "declares field shiftPrec");
        check(fs.contains("treeInfoKey"), "declares field treeInfoKey");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
