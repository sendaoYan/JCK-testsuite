/*
 * @test
 * @summary com.sun.tools.javac.api.JavacTaskImpl conformance: hierarchy and declared members via reflection.
 * @run main JavacTaskImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavacTaskImplTest {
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
        Class<?> c = load("com.sun.tools.javac.api.JavacTaskImpl");
        check(c.getName().equals("com.sun.tools.javac.api.JavacTaskImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.api.BasicJavacTask"), "superclass com.sun.tools.javac.api.BasicJavacTask");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("analyze"), "declares analyze");
        check(ms.contains("asJavaFileObject"), "declares asJavaFileObject");
        check(ms.contains("call"), "declares call");
        check(ms.contains("cleanup"), "declares cleanup");
        check(ms.contains("doCall"), "declares doCall");
        check(ms.contains("enter"), "declares enter");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getElements"), "declares getElements");
        check(ms.contains("getTypeMirror"), "declares getTypeMirror");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("handleFlowResults"), "declares handleFlowResults");
        check(ms.contains("initContext"), "declares initContext");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseType"), "declares parseType");
        check(ms.contains("pathFor"), "declares pathFor");
        check(ms.contains("prepareCompiler"), "declares prepareCompiler");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("setProcessors"), "declares setProcessors");
        check(ms.contains("toArray"), "declares toArray");
        check(ms.contains("toList"), "declares toList");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("args"), "declares field args");
        check(fs.contains("classNames"), "declares field classNames");
        check(fs.contains("compiler"), "declares field compiler");
        check(fs.contains("compilerMain"), "declares field compilerMain");
        check(fs.contains("fileObjects"), "declares field fileObjects");
        check(fs.contains("genList"), "declares field genList");
        check(fs.contains("locale"), "declares field locale");
        check(fs.contains("notYetEntered"), "declares field notYetEntered");
        check(fs.contains("parsed"), "declares field parsed");
        check(fs.contains("processors"), "declares field processors");
        check(fs.contains("result"), "declares field result");
        check(fs.contains("used"), "declares field used");
        check(hasCtor(c, "com.sun.tools.javac.main.Main", "[Ljava.lang.String;", "[Ljava.lang.String;", "com.sun.tools.javac.util.Context", "com.sun.tools.javac.util.List"), "declares ctor(com.sun.tools.javac.main.Main,[Ljava.lang.String;,[Ljava.lang.String;,com.sun.tools.javac.util.Context,com.sun.tools.javac.util.List)");
        check(hasCtor(c, "com.sun.tools.javac.main.Main", "java.lang.Iterable", "com.sun.tools.javac.util.Context", "java.lang.Iterable", "java.lang.Iterable"), "declares ctor(com.sun.tools.javac.main.Main,java.lang.Iterable,com.sun.tools.javac.util.Context,java.lang.Iterable,java.lang.Iterable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
