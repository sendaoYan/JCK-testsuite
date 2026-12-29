/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.ComplexTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main ComplexTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ComplexTypeImplTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.ComplexTypeImpl");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.ComplexTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.AttributesHolder"), "superclass com.sun.xml.internal.xsom.impl.AttributesHolder");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.xml.internal.xsom.XSComplexType"), "implements com.sun.xml.internal.xsom.XSComplexType");
        check(in.contains("com.sun.xml.internal.xsom.impl.Ref$ComplexType"), "implements com.sun.xml.internal.xsom.impl.Ref$ComplexType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("apply"), "declares apply");
        check(ms.contains("asComplexType"), "declares asComplexType");
        check(ms.contains("asSimpleType"), "declares asSimpleType");
        check(ms.contains("getAttributeUse"), "declares getAttributeUse");
        check(ms.contains("getAttributeUses"), "declares getAttributeUses");
        check(ms.contains("getAttributeWildcard"), "declares getAttributeWildcard");
        check(ms.contains("getBaseType"), "declares getBaseType");
        check(ms.contains("getContentType"), "declares getContentType");
        check(ms.contains("getDerivationMethod"), "declares getDerivationMethod");
        check(ms.contains("getElementDecls"), "declares getElementDecls");
        check(ms.contains("getExplicitContent"), "declares getExplicitContent");
        check(ms.contains("getRedefinedBy"), "declares getRedefinedBy");
        check(ms.contains("getRedefinedCount"), "declares getRedefinedCount");
        check(ms.contains("getScope"), "declares getScope");
        check(ms.contains("getSubtypes"), "declares getSubtypes");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isComplexType"), "declares isComplexType");
        check(ms.contains("isDerivedFrom"), "declares isDerivedFrom");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isMixed"), "declares isMixed");
        check(ms.contains("isSimpleType"), "declares isSimpleType");
        check(ms.contains("isSubstitutionProhibited"), "declares isSubstitutionProhibited");
        check(ms.contains("iterateAttributeUses"), "declares iterateAttributeUses");
        check(ms.contains("listSubstitutables"), "declares listSubstitutables");
        check(ms.contains("redefine"), "declares redefine");
        check(ms.contains("setContentType"), "declares setContentType");
        check(ms.contains("setExplicitContent"), "declares setExplicitContent");
        check(ms.contains("setScope"), "declares setScope");
        check(ms.contains("setWildcard"), "declares setWildcard");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_abstract"), "declares field _abstract");
        check(fs.contains("baseType"), "declares field baseType");
        check(fs.contains("blockValue"), "declares field blockValue");
        check(fs.contains("contentType"), "declares field contentType");
        check(fs.contains("derivationMethod"), "declares field derivationMethod");
        check(fs.contains("explicitContent"), "declares field explicitContent");
        check(fs.contains("finalValue"), "declares field finalValue");
        check(fs.contains("localAttWildcard"), "declares field localAttWildcard");
        check(fs.contains("mixed"), "declares field mixed");
        check(fs.contains("redefinedBy"), "declares field redefinedBy");
        check(fs.contains("redefiningCount"), "declares field redefiningCount");
        check(fs.contains("scope"), "declares field scope");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "java.lang.String", "boolean", "boolean", "int", "com.sun.xml.internal.xsom.impl.Ref$Type", "int", "int", "boolean"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,java.lang.String,boolean,boolean,int,com.sun.xml.internal.xsom.impl.Ref$Type,int,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
