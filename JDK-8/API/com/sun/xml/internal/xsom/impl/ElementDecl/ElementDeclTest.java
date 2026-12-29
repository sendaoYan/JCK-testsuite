/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.ElementDecl conformance: hierarchy and declared members via reflection.
 * @run main ElementDeclTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ElementDeclTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.ElementDecl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.ElementDecl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.DeclarationImpl"), "superclass com.sun.xml.internal.xsom.impl.DeclarationImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSElementDecl"), "implements com.sun.xml.internal.xsom.XSElementDecl");
        check(in.contains("com.sun.xml.internal.xsom.impl.Ref$Term"), "implements com.sun.xml.internal.xsom.impl.Ref$Term");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addSubstitutable"), "declares addSubstitutable");
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asElementDecl"), "declares asElementDecl");
        check(ms.contains("asModelGroup"), "declares asModelGroup");
        check(ms.contains("asModelGroupDecl"), "declares asModelGroupDecl");
        check(ms.contains("asWildcard"), "declares asWildcard");
        check(ms.contains("canBeSubstitutedBy"), "declares canBeSubstitutedBy");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getFixedValue"), "declares getFixedValue");
        check(ms.contains("getForm"), "declares getForm");
        check(ms.contains("getIdentityConstraints"), "declares getIdentityConstraints");
        check(ms.contains("getSubstAffiliation"), "declares getSubstAffiliation");
        check(ms.contains("getSubstitutables"), "declares getSubstitutables");
        check(ms.contains("getTerm"), "declares getTerm");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isElementDecl"), "declares isElementDecl");
        check(ms.contains("isModelGroup"), "declares isModelGroup");
        check(ms.contains("isModelGroupDecl"), "declares isModelGroupDecl");
        check(ms.contains("isNillable"), "declares isNillable");
        check(ms.contains("isSubstitutionDisallowed"), "declares isSubstitutionDisallowed");
        check(ms.contains("isSubstitutionExcluded"), "declares isSubstitutionExcluded");
        check(ms.contains("isWildcard"), "declares isWildcard");
        check(ms.contains("listSubstitutables"), "declares listSubstitutables");
        check(ms.contains("updateSubstitutabilityMap"), "declares updateSubstitutabilityMap");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_abstract"), "declares field _abstract");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("fixedValue"), "declares field fixedValue");
        check(fs.contains("form"), "declares field form");
        check(fs.contains("idConstraints"), "declares field idConstraints");
        check(fs.contains("nillable"), "declares field nillable");
        check(fs.contains("substDisallowed"), "declares field substDisallowed");
        check(fs.contains("substExcluded"), "declares field substExcluded");
        check(fs.contains("substHead"), "declares field substHead");
        check(fs.contains("substitutables"), "declares field substitutables");
        check(fs.contains("substitutablesView"), "declares field substitutablesView");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.PatcherManager", "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "java.lang.String", "java.lang.String", "boolean", "com.sun.xml.internal.xsom.XmlString", "com.sun.xml.internal.xsom.XmlString", "boolean", "boolean", "java.lang.Boolean", "com.sun.xml.internal.xsom.impl.Ref$Type", "com.sun.xml.internal.xsom.impl.Ref$Element", "int", "int", "java.util.List"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.PatcherManager,com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,java.lang.String,java.lang.String,boolean,com.sun.xml.internal.xsom.XmlString,com.sun.xml.internal.xsom.XmlString,boolean,boolean,java.lang.Boolean,com.sun.xml.internal.xsom.impl.Ref$Type,com.sun.xml.internal.xsom.impl.Ref$Element,int,int,java.util.List)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
