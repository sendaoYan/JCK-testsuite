/*
 * @test
 * @summary com.sun.tools.javadoc.RootDocImpl conformance: hierarchy and declared members via reflection.
 * @run main RootDocImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RootDocImplTest {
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
        Class<?> c = load("com.sun.tools.javadoc.RootDocImpl");
        check(c.getName().equals("com.sun.tools.javadoc.RootDocImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javadoc.DocImpl"), "superclass com.sun.tools.javadoc.DocImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.javadoc.RootDoc"), "implements com.sun.javadoc.RootDoc");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("classNamed"), "declares classNamed");
        check(ms.contains("classes"), "declares classes");
        check(ms.contains("documentation"), "declares documentation");
        check(ms.contains("getFileManager"), "declares getFileManager");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getOverviewPath"), "declares getOverviewPath");
        check(ms.contains("initDocLint"), "declares initDocLint");
        check(ms.contains("initJavaScriptScanner"), "declares initJavaScriptScanner");
        check(ms.contains("isFunctionalInterface"), "declares isFunctionalInterface");
        check(ms.contains("isIncluded"), "declares isIncluded");
        check(ms.contains("name"), "declares name");
        check(ms.contains("options"), "declares options");
        check(ms.contains("packageNamed"), "declares packageNamed");
        check(ms.contains("position"), "declares position");
        check(ms.contains("printError"), "declares printError");
        check(ms.contains("printNotice"), "declares printNotice");
        check(ms.contains("printWarning"), "declares printWarning");
        check(ms.contains("qualifiedName"), "declares qualifiedName");
        check(ms.contains("setClasses"), "declares setClasses");
        check(ms.contains("setPackages"), "declares setPackages");
        check(ms.contains("showTagMessages"), "declares showTagMessages");
        check(ms.contains("specifiedClasses"), "declares specifiedClasses");
        check(ms.contains("specifiedPackages"), "declares specifiedPackages");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cmdLineClasses"), "declares field cmdLineClasses");
        check(fs.contains("cmdLinePackages"), "declares field cmdLinePackages");
        check(fs.contains("options"), "declares field options");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.util.List", "com.sun.tools.javac.util.List"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.util.List,com.sun.tools.javac.util.List)");
        check(hasCtor(c, "com.sun.tools.javadoc.DocEnv", "com.sun.tools.javac.util.List", "com.sun.tools.javac.util.List", "com.sun.tools.javac.util.List"), "declares ctor(com.sun.tools.javadoc.DocEnv,com.sun.tools.javac.util.List,com.sun.tools.javac.util.List,com.sun.tools.javac.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
