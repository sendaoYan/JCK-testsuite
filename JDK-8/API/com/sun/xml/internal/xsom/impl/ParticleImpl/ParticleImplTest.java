/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.ParticleImpl conformance: hierarchy and declared members via reflection.
 * @run main ParticleImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ParticleImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.ParticleImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.ParticleImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.ComponentImpl"), "superclass com.sun.xml.internal.xsom.impl.ComponentImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSParticle"), "implements com.sun.xml.internal.xsom.XSParticle");
        check(in.contains("com.sun.xml.internal.xsom.impl.ContentTypeImpl"), "implements com.sun.xml.internal.xsom.impl.ContentTypeImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asEmpty"), "declares asEmpty");
        check(ms.contains("asParticle"), "declares asParticle");
        check(ms.contains("asSimpleType"), "declares asSimpleType");
        check(ms.contains("getContentType"), "declares getContentType");
        check(ms.contains("getForeignAttributes"), "declares getForeignAttributes");
        check(ms.contains("getMaxOccurs"), "declares getMaxOccurs");
        check(ms.contains("getMinOccurs"), "declares getMinOccurs");
        check(ms.contains("getTerm"), "declares getTerm");
        check(ms.contains("isRepeated"), "declares isRepeated");
        check(ms.contains("redefine"), "declares redefine");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("maxOccurs"), "declares field maxOccurs");
        check(fs.contains("minOccurs"), "declares field minOccurs");
        check(fs.contains("term"), "declares field term");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "com.sun.xml.internal.xsom.impl.Ref$Term", "org.xml.sax.Locator"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,com.sun.xml.internal.xsom.impl.Ref$Term,org.xml.sax.Locator)");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "com.sun.xml.internal.xsom.impl.Ref$Term", "org.xml.sax.Locator", "int", "int"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,com.sun.xml.internal.xsom.impl.Ref$Term,org.xml.sax.Locator,int,int)");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "com.sun.xml.internal.xsom.impl.Ref$Term", "org.xml.sax.Locator", "java.math.BigInteger", "java.math.BigInteger"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,com.sun.xml.internal.xsom.impl.Ref$Term,org.xml.sax.Locator,java.math.BigInteger,java.math.BigInteger)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
