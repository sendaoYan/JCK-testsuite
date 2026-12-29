/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.AttributesHolder conformance: hierarchy and declared members via reflection.
 * @run main AttributesHolderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttributesHolderTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.AttributesHolder");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.AttributesHolder"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.DeclarationImpl"), "superclass com.sun.xml.internal.xsom.impl.DeclarationImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttGroup"), "declares addAttGroup");
        check(ms.contains("addAttributeUse"), "declares addAttributeUse");
        check(ms.contains("addProhibitedAttribute"), "declares addProhibitedAttribute");
        check(ms.contains("getAttGroups"), "declares getAttGroups");
        check(ms.contains("getAttributeUses"), "declares getAttributeUses");
        check(ms.contains("getDeclaredAttributeUse"), "declares getDeclaredAttributeUse");
        check(ms.contains("getDeclaredAttributeUses"), "declares getDeclaredAttributeUses");
        check(ms.contains("iterateAttGroups"), "declares iterateAttGroups");
        check(ms.contains("iterateAttributeUses"), "declares iterateAttributeUses");
        check(ms.contains("iterateDeclaredAttributeUses"), "declares iterateDeclaredAttributeUses");
        check(ms.contains("setWildcard"), "declares setWildcard");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attGroups"), "declares field attGroups");
        check(fs.contains("attributes"), "declares field attributes");
        check(fs.contains("prohibitedAtts"), "declares field prohibitedAtts");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl", "com.sun.xml.internal.xsom.impl.AnnotationImpl", "org.xml.sax.Locator", "com.sun.xml.internal.xsom.impl.ForeignAttributesImpl", "java.lang.String", "boolean"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl,com.sun.xml.internal.xsom.impl.AnnotationImpl,org.xml.sax.Locator,com.sun.xml.internal.xsom.impl.ForeignAttributesImpl,java.lang.String,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
