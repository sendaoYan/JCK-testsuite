/*
 * @test
 * @summary sun.tools.javac.SourceClass conformance: hierarchy and declared members via reflection.
 * @run main SourceClassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceClassTest {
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
        Class<?> c = load("sun.tools.javac.SourceClass");
        check(c.getName().equals("sun.tools.javac.SourceClass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.tools.java.ClassDefinition"), "superclass sun.tools.java.ClassDefinition");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDependency"), "declares addDependency");
        check(ms.contains("addMember"), "declares addMember");
        check(ms.contains("addMirandaMethods"), "declares addMirandaMethods");
        check(ms.contains("assertModifiers"), "declares assertModifiers");
        check(ms.contains("basicCheck"), "declares basicCheck");
        check(ms.contains("check"), "declares check");
        check(ms.contains("checkBlankFinals"), "declares checkBlankFinals");
        check(ms.contains("checkInsideClass"), "declares checkInsideClass");
        check(ms.contains("checkInternal"), "declares checkInternal");
        check(ms.contains("checkLocalClass"), "declares checkLocalClass");
        check(ms.contains("checkMembers"), "declares checkMembers");
        check(ms.contains("checkSourceFile"), "declares checkSourceFile");
        check(ms.contains("checkSupers"), "declares checkSupers");
        check(ms.contains("classModifierString"), "declares classModifierString");
        check(ms.contains("compile"), "declares compile");
        check(ms.contains("compileClass"), "declares compileClass");
        check(ms.contains("findLookupContext"), "declares findLookupContext");
        check(ms.contains("getAbsoluteName"), "declares getAbsoluteName");
        check(ms.contains("getAccessMember"), "declares getAccessMember");
        check(ms.contains("getClassLiteralLookup"), "declares getClassLiteralLookup");
        check(ms.contains("getEndPosition"), "declares getEndPosition");
        check(ms.contains("getImports"), "declares getImports");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("getThisArgument"), "declares getThisArgument");
        check(ms.contains("getUpdateMember"), "declares getUpdateMember");
        check(ms.contains("inlineLocalClass"), "declares inlineLocalClass");
        check(ms.contains("maybeCheck"), "declares maybeCheck");
        check(ms.contains("noteUsedBy"), "declares noteUsedBy");
        check(ms.contains("printClassDependencies"), "declares printClassDependencies");
        check(ms.contains("reportDeprecated"), "declares reportDeprecated");
        check(ms.contains("resolveAnonymousStructure"), "declares resolveAnonymousStructure");
        check(ms.contains("resolveSuper"), "declares resolveSuper");
        check(ms.contains("resolveSupers"), "declares resolveSupers");
        check(ms.contains("resolveTypeStructure"), "declares resolveTypeStructure");
        check(ms.contains("setEndPosition"), "declares setEndPosition");
        check(ms.contains("setupEnv"), "declares setupEnv");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("active"), "declares field active");
        check(fs.contains("basicCheckDone"), "declares field basicCheckDone");
        check(fs.contains("basicChecking"), "declares field basicChecking");
        check(fs.contains("classModifierBits"), "declares field classModifierBits");
        check(fs.contains("classModifierNames"), "declares field classModifierNames");
        check(fs.contains("defConstructor"), "declares field defConstructor");
        check(fs.contains("deps"), "declares field deps");
        check(fs.contains("dummyArgumentType"), "declares field dummyArgumentType");
        check(fs.contains("endPosition"), "declares field endPosition");
        check(fs.contains("inlinedLocalClass"), "declares field inlinedLocalClass");
        check(fs.contains("lookup"), "declares field lookup");
        check(fs.contains("resolving"), "declares field resolving");
        check(fs.contains("sourceFileChecked"), "declares field sourceFileChecked");
        check(fs.contains("supersChecked"), "declares field supersChecked");
        check(fs.contains("tab"), "declares field tab");
        check(fs.contains("thisArg"), "declares field thisArg");
        check(fs.contains("toplevelEnv"), "declares field toplevelEnv");
        check(hasCtor(c, "sun.tools.java.Environment", "long", "sun.tools.java.ClassDeclaration", "java.lang.String", "int", "sun.tools.java.IdentifierToken", "[Lsun.tools.java.IdentifierToken;", "sun.tools.javac.SourceClass", "sun.tools.java.Identifier"), "declares ctor(sun.tools.java.Environment,long,sun.tools.java.ClassDeclaration,java.lang.String,int,sun.tools.java.IdentifierToken,[Lsun.tools.java.IdentifierToken;,sun.tools.javac.SourceClass,sun.tools.java.Identifier)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
