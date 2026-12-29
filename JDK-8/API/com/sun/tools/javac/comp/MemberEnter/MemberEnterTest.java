/*
 * @test
 * @summary com.sun.tools.javac.comp.MemberEnter conformance: hierarchy and declared members via reflection.
 * @run main MemberEnterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MemberEnterTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.MemberEnter");
        check(c.getName().equals("com.sun.tools.javac.comp.MemberEnter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.JCTree$Visitor"), "superclass com.sun.tools.javac.tree.JCTree$Visitor");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.javac.code.Symbol$Completer"), "implements com.sun.tools.javac.code.Symbol$Completer");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("DefaultConstructor"), "declares DefaultConstructor");
        check(ms.contains("SuperCall"), "declares SuperCall");
        check(ms.contains("actualEnterAnnotations"), "declares actualEnterAnnotations");
        check(ms.contains("actualEnterTypeAnnotations"), "declares actualEnterTypeAnnotations");
        check(ms.contains("addEnumMembers"), "declares addEnumMembers");
        check(ms.contains("annotateDefaultValueLater"), "declares annotateDefaultValueLater");
        check(ms.contains("annotateLater"), "declares annotateLater");
        check(ms.contains("attribImportType"), "declares attribImportType");
        check(ms.contains("baseEnv"), "declares baseEnv");
        check(ms.contains("checkReceiver"), "declares checkReceiver");
        check(ms.contains("checkType"), "declares checkType");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("createDefaultConstructorParams"), "declares createDefaultConstructorParams");
        check(ms.contains("enterDefaultValue"), "declares enterDefaultValue");
        check(ms.contains("enumBase"), "declares enumBase");
        check(ms.contains("finish"), "declares finish");
        check(ms.contains("finishClass"), "declares finishClass");
        check(ms.contains("getInitEnv"), "declares getInitEnv");
        check(ms.contains("getMethodEnv"), "declares getMethodEnv");
        check(ms.contains("hasDeprecatedAnnotation"), "declares hasDeprecatedAnnotation");
        check(ms.contains("importAll"), "declares importAll");
        check(ms.contains("importNamed"), "declares importNamed");
        check(ms.contains("importNamedStatic"), "declares importNamedStatic");
        check(ms.contains("importStaticAll"), "declares importStaticAll");
        check(ms.contains("initEnv"), "declares initEnv");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("memberEnter"), "declares memberEnter");
        check(ms.contains("methodEnv"), "declares methodEnv");
        check(ms.contains("modelMissingTypes"), "declares modelMissingTypes");
        check(ms.contains("needsLazyConstValue"), "declares needsLazyConstValue");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("staticImportAccessible"), "declares staticImportAccessible");
        check(ms.contains("typeAnnotate"), "declares typeAnnotate");
        check(ms.contains("visitErroneous"), "declares visitErroneous");
        check(ms.contains("visitImport"), "declares visitImport");
        check(ms.contains("visitMethodDef"), "declares visitMethodDef");
        check(ms.contains("visitTopLevel"), "declares visitTopLevel");
        check(ms.contains("visitTree"), "declares visitTree");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allowRepeatedAnnos"), "declares field allowRepeatedAnnos");
        check(fs.contains("allowTypeAnnos"), "declares field allowTypeAnnos");
        check(fs.contains("annotate"), "declares field annotate");
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("checkClash"), "declares field checkClash");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("completionEnabled"), "declares field completionEnabled");
        check(fs.contains("deferredLintHandler"), "declares field deferredLintHandler");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("env"), "declares field env");
        check(fs.contains("halfcompleted"), "declares field halfcompleted");
        check(fs.contains("isFirst"), "declares field isFirst");
        check(fs.contains("lint"), "declares field lint");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("memberEnterKey"), "declares field memberEnterKey");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("todo"), "declares field todo");
        check(fs.contains("typeAnnotations"), "declares field typeAnnotations");
        check(fs.contains("typeEnvs"), "declares field typeEnvs");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
