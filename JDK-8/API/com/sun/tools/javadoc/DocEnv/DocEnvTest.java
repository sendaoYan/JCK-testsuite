/*
 * @test
 * @summary com.sun.tools.javadoc.DocEnv conformance: hierarchy and declared members via reflection.
 * @run main DocEnvTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DocEnvTest {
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
        Class<?> c = load("com.sun.tools.javadoc.DocEnv");
        check(c.getName().equals("com.sun.tools.javadoc.DocEnv"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("error"), "declares error");
        check(ms.contains("exit"), "declares exit");
        check(ms.contains("getAnnotationTypeElementDoc"), "declares getAnnotationTypeElementDoc");
        check(ms.contains("getClassDoc"), "declares getClassDoc");
        check(ms.contains("getClassSymbol"), "declares getClassSymbol");
        check(ms.contains("getConstructorDoc"), "declares getConstructorDoc");
        check(ms.contains("getEncoding"), "declares getEncoding");
        check(ms.contains("getFieldDoc"), "declares getFieldDoc");
        check(ms.contains("getMethodDoc"), "declares getMethodDoc");
        check(ms.contains("getPackageDoc"), "declares getPackageDoc");
        check(ms.contains("getParameterizedType"), "declares getParameterizedType");
        check(ms.contains("getTreePath"), "declares getTreePath");
        check(ms.contains("initDoclint"), "declares initDoclint");
        check(ms.contains("initJavaScriptScanner"), "declares initJavaScriptScanner");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAnnotationType"), "declares isAnnotationType");
        check(ms.contains("isVisible"), "declares isVisible");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("lookupClass"), "declares lookupClass");
        check(ms.contains("lookupPackage"), "declares lookupPackage");
        check(ms.contains("makeAnnotationTypeElementDoc"), "declares makeAnnotationTypeElementDoc");
        check(ms.contains("makeClassDoc"), "declares makeClassDoc");
        check(ms.contains("makeConstructorDoc"), "declares makeConstructorDoc");
        check(ms.contains("makeFieldDoc"), "declares makeFieldDoc");
        check(ms.contains("makeMethodDoc"), "declares makeMethodDoc");
        check(ms.contains("makePackageDoc"), "declares makePackageDoc");
        check(ms.contains("notice"), "declares notice");
        check(ms.contains("printError"), "declares printError");
        check(ms.contains("printNotice"), "declares printNotice");
        check(ms.contains("printWarning"), "declares printWarning");
        check(ms.contains("setEncoding"), "declares setEncoding");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("setSilent"), "declares setSilent");
        check(ms.contains("shouldDocument"), "declares shouldDocument");
        check(ms.contains("showTagMessages"), "declares showTagMessages");
        check(ms.contains("translateModifiers"), "declares translateModifiers");
        check(ms.contains("warning"), "declares warning");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("breakiterator"), "declares field breakiterator");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("classMap"), "declares field classMap");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("docClasses"), "declares field docClasses");
        check(fs.contains("docEnvKey"), "declares field docEnvKey");
        check(fs.contains("doclint"), "declares field doclint");
        check(fs.contains("doclocale"), "declares field doclocale");
        check(fs.contains("encoding"), "declares field encoding");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("externalizableSym"), "declares field externalizableSym");
        check(fs.contains("fieldMap"), "declares field fieldMap");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("javaScriptScanner"), "declares field javaScriptScanner");
        check(fs.contains("legacyDoclet"), "declares field legacyDoclet");
        check(fs.contains("messager"), "declares field messager");
        check(fs.contains("methodMap"), "declares field methodMap");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("packageMap"), "declares field packageMap");
        check(fs.contains("quiet"), "declares field quiet");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("showAccess"), "declares field showAccess");
        check(fs.contains("silent"), "declares field silent");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("treePaths"), "declares field treePaths");
        check(fs.contains("types"), "declares field types");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
