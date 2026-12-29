/*
 * @test
 * @summary sun.tools.tree.Context conformance: hierarchy and declared members via reflection.
 * @run main ContextTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ContextTest {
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
        Class<?> c = load("sun.tools.tree.Context");
        check(c.getName().equals("sun.tools.tree.Context"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canReach"), "declares canReach");
        check(ms.contains("checkBackBranch"), "declares checkBackBranch");
        check(ms.contains("declare"), "declares declare");
        check(ms.contains("declareFieldNumber"), "declares declareFieldNumber");
        check(ms.contains("findOuterLink"), "declares findOuterLink");
        check(ms.contains("findScope"), "declares findScope");
        check(ms.contains("getApparentClassName"), "declares getApparentClassName");
        check(ms.contains("getApparentField"), "declares getApparentField");
        check(ms.contains("getBreakContext"), "declares getBreakContext");
        check(ms.contains("getClassCommon"), "declares getClassCommon");
        check(ms.contains("getContinueContext"), "declares getContinueContext");
        check(ms.contains("getElement"), "declares getElement");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getFieldCommon"), "declares getFieldCommon");
        check(ms.contains("getFieldNumber"), "declares getFieldNumber");
        check(ms.contains("getInlineContext"), "declares getInlineContext");
        check(ms.contains("getInlineMemberContext"), "declares getInlineMemberContext");
        check(ms.contains("getLabelContext"), "declares getLabelContext");
        check(ms.contains("getLocalClass"), "declares getLocalClass");
        check(ms.contains("getLocalField"), "declares getLocalField");
        check(ms.contains("getReturnContext"), "declares getReturnContext");
        check(ms.contains("getScopeNumber"), "declares getScopeNumber");
        check(ms.contains("getThisNumber"), "declares getThisNumber");
        check(ms.contains("getTryExitContext"), "declares getTryExitContext");
        check(ms.contains("getVarNumber"), "declares getVarNumber");
        check(ms.contains("isInScope"), "declares isInScope");
        check(ms.contains("makeReference"), "declares makeReference");
        check(ms.contains("match"), "declares match");
        check(ms.contains("newEnvironment"), "declares newEnvironment");
        check(ms.contains("noteReference"), "declares noteReference");
        check(ms.contains("outerLinkExists"), "declares outerLinkExists");
        check(ms.contains("removeAdditionalVars"), "declares removeAdditionalVars");
        check(ms.contains("resolveName"), "declares resolveName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("field"), "declares field field");
        check(fs.contains("frameNumber"), "declares field frameNumber");
        check(fs.contains("locals"), "declares field locals");
        check(fs.contains("node"), "declares field node");
        check(fs.contains("prev"), "declares field prev");
        check(fs.contains("scopeNumber"), "declares field scopeNumber");
        check(fs.contains("varNumber"), "declares field varNumber");
        check(hasCtor(c, "sun.tools.tree.Context"), "declares ctor(sun.tools.tree.Context)");
        check(hasCtor(c, "sun.tools.tree.Context", "sun.tools.java.ClassDefinition"), "declares ctor(sun.tools.tree.Context,sun.tools.java.ClassDefinition)");
        check(hasCtor(c, "sun.tools.tree.Context", "sun.tools.java.MemberDefinition"), "declares ctor(sun.tools.tree.Context,sun.tools.java.MemberDefinition)");
        check(hasCtor(c, "sun.tools.tree.Context", "sun.tools.tree.Node"), "declares ctor(sun.tools.tree.Context,sun.tools.tree.Node)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
