/*
 * @test
 * @summary sun.tools.javac.SourceMember conformance: hierarchy and declared members via reflection.
 * @run main SourceMemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceMemberTest {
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
        Class<?> c = load("sun.tools.javac.SourceMember");
        check(c.getName().equals("sun.tools.javac.SourceMember"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.MemberDefinition"), "superclass sun.tools.java.MemberDefinition");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addOuterThis"), "declares addOuterThis");
        check(ms.contains("addUplevelArguments"), "declares addUplevelArguments");
        check(ms.contains("check"), "declares check");
        check(ms.contains("code"), "declares code");
        check(ms.contains("codeInit"), "declares codeInit");
        check(ms.contains("createArgumentFields"), "declares createArgumentFields");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getDefaultSuperCall"), "declares getDefaultSuperCall");
        check(ms.contains("getDefiningClassDeclaration"), "declares getDefiningClassDeclaration");
        check(ms.contains("getExceptions"), "declares getExceptions");
        check(ms.contains("getInitialValue"), "declares getInitialValue");
        check(ms.contains("getOuterThisArg"), "declares getOuterThisArg");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("inline"), "declares inline");
        check(ms.contains("isInlineable"), "declares isInlineable");
        check(ms.contains("print"), "declares print");
        check(ms.contains("reportDeprecated"), "declares reportDeprecated");
        check(ms.contains("resolveTypeStructure"), "declares resolveTypeStructure");
        check(ms.contains("setExceptions"), "declares setExceptions");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CHECKED"), "declares field CHECKED");
        check(fs.contains("CHECKING"), "declares field CHECKING");
        check(fs.contains("ERROR"), "declares field ERROR");
        check(fs.contains("INLINED"), "declares field INLINED");
        check(fs.contains("INLINING"), "declares field INLINING");
        check(fs.contains("PARSED"), "declares field PARSED");
        check(fs.contains("abstractSource"), "declares field abstractSource");
        check(fs.contains("args"), "declares field args");
        check(fs.contains("outerThisArg"), "declares field outerThisArg");
        check(fs.contains("resolved"), "declares field resolved");
        check(fs.contains("status"), "declares field status");
        check(hasCtor(c, "long", "sun.tools.java.ClassDefinition", "java.lang.String", "int", "sun.tools.java.Type", "sun.tools.java.Identifier", "java.util.Vector", "[Lsun.tools.java.IdentifierToken;", "sun.tools.tree.Node"), "declares ctor(long,sun.tools.java.ClassDefinition,java.lang.String,int,sun.tools.java.Type,sun.tools.java.Identifier,java.util.Vector,[Lsun.tools.java.IdentifierToken;,sun.tools.tree.Node)");
        check(hasCtor(c, "sun.tools.java.ClassDefinition"), "declares ctor(sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.tools.java.MemberDefinition", "sun.tools.java.ClassDefinition", "sun.tools.java.Environment"), "declares ctor(sun.tools.java.MemberDefinition,sun.tools.java.ClassDefinition,sun.tools.java.Environment)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
