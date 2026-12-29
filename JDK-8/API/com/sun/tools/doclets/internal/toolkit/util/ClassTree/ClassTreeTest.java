/*
 * @test
 * @summary com.sun.tools.doclets.internal.toolkit.util.ClassTree conformance: hierarchy and declared members via reflection.
 * @run main ClassTreeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTreeTest {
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
        Class<?> c = load("com.sun.tools.doclets.internal.toolkit.util.ClassTree");
        check(c.getName().equals("com.sun.tools.doclets.internal.toolkit.util.ClassTree"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("add"), "declares add");
        check(ms.contains("allSubs"), "declares allSubs");
        check(ms.contains("baseAnnotationTypes"), "declares baseAnnotationTypes");
        check(ms.contains("baseEnums"), "declares baseEnums");
        check(ms.contains("baseclasses"), "declares baseclasses");
        check(ms.contains("baseinterfaces"), "declares baseinterfaces");
        check(ms.contains("buildTree"), "declares buildTree");
        check(ms.contains("get"), "declares get");
        check(ms.contains("implementingclasses"), "declares implementingclasses");
        check(ms.contains("processInterface"), "declares processInterface");
        check(ms.contains("processType"), "declares processType");
        check(ms.contains("subclasses"), "declares subclasses");
        check(ms.contains("subinterfaces"), "declares subinterfaces");
        check(ms.contains("subs"), "declares subs");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("baseAnnotationTypes"), "declares field baseAnnotationTypes");
        check(fs.contains("baseEnums"), "declares field baseEnums");
        check(fs.contains("baseclasses"), "declares field baseclasses");
        check(fs.contains("baseinterfaces"), "declares field baseinterfaces");
        check(fs.contains("implementingclasses"), "declares field implementingclasses");
        check(fs.contains("subAnnotationTypes"), "declares field subAnnotationTypes");
        check(fs.contains("subEnums"), "declares field subEnums");
        check(fs.contains("subclasses"), "declares field subclasses");
        check(fs.contains("subinterfaces"), "declares field subinterfaces");
        check(hasCtor(c, "[Lcom.sun.javadoc.ClassDoc;", "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor([Lcom.sun.javadoc.ClassDoc;,com.sun.tools.doclets.internal.toolkit.Configuration)");
        check(hasCtor(c, "com.sun.javadoc.RootDoc", "com.sun.tools.doclets.internal.toolkit.Configuration"), "declares ctor(com.sun.javadoc.RootDoc,com.sun.tools.doclets.internal.toolkit.Configuration)");
        check(hasCtor(c, "com.sun.tools.doclets.internal.toolkit.Configuration", "boolean"), "declares ctor(com.sun.tools.doclets.internal.toolkit.Configuration,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
