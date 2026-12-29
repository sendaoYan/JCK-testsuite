/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.ModelGroupImpl conformance: hierarchy and declared members via reflection.
 * @run main ModelGroupImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ModelGroupImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.ModelGroupImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.ModelGroupImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.ComponentImpl"), "superclass com.sun.xml.internal.xsom.impl.ComponentImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSModelGroup"), "implements com.sun.xml.internal.xsom.XSModelGroup");
        check(in.contains("com.sun.xml.internal.xsom.impl.Ref$Term"), "implements com.sun.xml.internal.xsom.impl.Ref$Term");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asElementDecl"), "declares asElementDecl");
        check(ms.contains("asModelGroup"), "declares asModelGroup");
        check(ms.contains("asModelGroupDecl"), "declares asModelGroupDecl");
        check(ms.contains("asWildcard"), "declares asWildcard");
        check(ms.contains("getChild"), "declares getChild");
        check(ms.contains("getChildren"), "declares getChildren");
        check(ms.contains("getCompositor"), "declares getCompositor");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getTerm"), "declares getTerm");
        check(ms.contains("isElementDecl"), "declares isElementDecl");
        check(ms.contains("isModelGroup"), "declares isModelGroup");
        check(ms.contains("isModelGroupDecl"), "declares isModelGroupDecl");
        check(ms.contains("isWildcard"), "declares isWildcard");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("redefine"), "declares redefine");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("children"), "declares field children");
        check(fs.contains("compositor"), "declares field compositor");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "com.sun.xml.internal.xsom.XSModelGroup$Compositor", "[Lcom.sun.xml.internal.xsom.impl.ParticleImpl;"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,com.sun.xml.internal.xsom.XSModelGroup$Compositor,[Lcom.sun.xml.internal.xsom.impl.ParticleImpl;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
