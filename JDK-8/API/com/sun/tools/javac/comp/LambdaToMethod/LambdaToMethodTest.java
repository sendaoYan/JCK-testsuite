/*
 * @test
 * @summary com.sun.tools.javac.comp.LambdaToMethod conformance: hierarchy and declared members via reflection.
 * @run main LambdaToMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LambdaToMethodTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.LambdaToMethod");
        check(c.getName().equals("com.sun.tools.javac.comp.LambdaToMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.tree.TreeTranslator"), "superclass com.sun.tools.javac.tree.TreeTranslator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addDeserializationCase"), "declares addDeserializationCase");
        check(ms.contains("bsmStaticArgToType"), "declares bsmStaticArgToType");
        check(ms.contains("bsmStaticArgToTypes"), "declares bsmStaticArgToTypes");
        check(ms.contains("classSig"), "declares classSig");
        check(ms.contains("convertArgs"), "declares convertArgs");
        check(ms.contains("deserGetter"), "declares deserGetter");
        check(ms.contains("deserTest"), "declares deserTest");
        check(ms.contains("eqTest"), "declares eqTest");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("makeDeserializeMethod"), "declares makeDeserializeMethod");
        check(ms.contains("makeIndyCall"), "declares makeIndyCall");
        check(ms.contains("makeLambdaBody"), "declares makeLambdaBody");
        check(ms.contains("makeLambdaExpressionBody"), "declares makeLambdaExpressionBody");
        check(ms.contains("makeLambdaStatementBody"), "declares makeLambdaStatementBody");
        check(ms.contains("makeMetafactoryIndyCall"), "declares makeMetafactoryIndyCall");
        check(ms.contains("makeNewClass"), "declares makeNewClass");
        check(ms.contains("makePrivateSyntheticMethod"), "declares makePrivateSyntheticMethod");
        check(ms.contains("makeSyntheticVar"), "declares makeSyntheticVar");
        check(ms.contains("makeThis"), "declares makeThis");
        check(ms.contains("referenceKind"), "declares referenceKind");
        check(ms.contains("setVarargsIfNeeded"), "declares setVarargsIfNeeded");
        check(ms.contains("translate"), "declares translate");
        check(ms.contains("translateTopLevelClass"), "declares translateTopLevelClass");
        check(ms.contains("typeSig"), "declares typeSig");
        check(ms.contains("typeToMethodType"), "declares typeToMethodType");
        check(ms.contains("visitClassDef"), "declares visitClassDef");
        check(ms.contains("visitIdent"), "declares visitIdent");
        check(ms.contains("visitLambda"), "declares visitLambda");
        check(ms.contains("visitReference"), "declares visitReference");
        check(ms.contains("visitSelect"), "declares visitSelect");
        check(ms.contains("visitVarDef"), "declares visitVarDef");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FLAG_BRIDGES"), "declares field FLAG_BRIDGES");
        check(fs.contains("FLAG_MARKERS"), "declares field FLAG_MARKERS");
        check(fs.contains("FLAG_SERIALIZABLE"), "declares field FLAG_SERIALIZABLE");
        check(fs.contains("analyzer"), "declares field analyzer");
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("attrEnv"), "declares field attrEnv");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("contextMap"), "declares field contextMap");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("dumpLambdaToMethodStats"), "declares field dumpLambdaToMethodStats");
        check(fs.contains("forceSerializable"), "declares field forceSerializable");
        check(fs.contains("kInfo"), "declares field kInfo");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("lower"), "declares field lower");
        check(fs.contains("make"), "declares field make");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("rs"), "declares field rs");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("transTypes"), "declares field transTypes");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("unlambdaKey"), "declares field unlambdaKey");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
