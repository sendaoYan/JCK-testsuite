/*
 * @test
 * @summary com.sun.tools.javadoc.ExecutableMemberDocImpl conformance: hierarchy and declared members via reflection.
 * @run main ExecutableMemberDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExecutableMemberDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.ExecutableMemberDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.ExecutableMemberDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.MemberDocImpl"), "superclass com.sun.tools.javadoc.MemberDocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.ExecutableMemberDoc"), "implements com.sun.javadoc.ExecutableMemberDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("flatSignature"), "declares flatSignature");
        check(ms.contains("generateKey"), "declares generateKey");
        check(ms.contains("getContainingClass"), "declares getContainingClass");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("isNative"), "declares isNative");
        check(ms.contains("isSynchronized"), "declares isSynchronized");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isVarArgs"), "declares isVarArgs");
        check(ms.contains("makeSignature"), "declares makeSignature");
        check(ms.contains("paramTags"), "declares paramTags");
        check(ms.contains("parameters"), "declares parameters");
        check(ms.contains("position"), "declares position");
        check(ms.contains("receiverType"), "declares receiverType");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("thrownExceptionTypes"), "declares thrownExceptionTypes");
        check(ms.contains("thrownExceptions"), "declares thrownExceptions");
        check(ms.contains("throwsTags"), "declares throwsTags");
        check(ms.contains("typeParamTags"), "declares typeParamTags");
        check(ms.contains("typeParameters"), "declares typeParameters");
        check(ms.contains("typeParametersString"), "declares typeParametersString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("sym"), "declares field sym");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$MethodSymbol"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$MethodSymbol)");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.code.Symbol$MethodSymbol", "com.sun.source.util.TreePath"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.code.Symbol$MethodSymbol,com.sun.source.util.TreePath)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
