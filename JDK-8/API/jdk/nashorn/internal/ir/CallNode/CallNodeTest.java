/*
 * @test
 * @summary jdk.nashorn.internal.ir.CallNode conformance: hierarchy and declared members via reflection.
 * @run main CallNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CallNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.CallNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.CallNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.LexicalContextExpression"), "superclass jdk.nashorn.internal.ir.LexicalContextExpression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.Optimistic"), "implements jdk.nashorn.internal.ir.Optimistic");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("canBeOptimistic"), "declares canBeOptimistic");
        check(ms.contains("getArgs"), "declares getArgs");
        check(ms.contains("getEvalArgs"), "declares getEvalArgs");
        check(ms.contains("getFunction"), "declares getFunction");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getMostOptimisticType"), "declares getMostOptimisticType");
        check(ms.contains("getMostPessimisticType"), "declares getMostPessimisticType");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isApplyToCall"), "declares isApplyToCall");
        check(ms.contains("isEval"), "declares isEval");
        check(ms.contains("isNew"), "declares isNew");
        check(ms.contains("setArgs"), "declares setArgs");
        check(ms.contains("setEvalArgs"), "declares setEvalArgs");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setFunction"), "declares setFunction");
        check(ms.contains("setIsApplyToCall"), "declares setIsApplyToCall");
        check(ms.contains("setProgramPoint"), "declares setProgramPoint");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IS_APPLY_TO_CALL"), "declares field IS_APPLY_TO_CALL");
        check(fs.contains("IS_NEW"), "declares field IS_NEW");
        check(fs.contains("args"), "declares field args");
        check(fs.contains("evalArgs"), "declares field evalArgs");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("function"), "declares field function");
        check(fs.contains("lineNumber"), "declares field lineNumber");
        check(fs.contains("optimisticType"), "declares field optimisticType");
        check(fs.contains("programPoint"), "declares field programPoint");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "int", "long", "int", "jdk.nashorn.internal.ir.Expression", "java.util.List", "boolean"), "declares ctor(int,long,int,jdk.nashorn.internal.ir.Expression,java.util.List,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.CallNode", "jdk.nashorn.internal.ir.Expression", "java.util.List", "int", "jdk.nashorn.internal.codegen.types.Type", "jdk.nashorn.internal.ir.CallNode$EvalArgs", "int"), "declares ctor(jdk.nashorn.internal.ir.CallNode,jdk.nashorn.internal.ir.Expression,java.util.List,int,jdk.nashorn.internal.codegen.types.Type,jdk.nashorn.internal.ir.CallNode$EvalArgs,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
