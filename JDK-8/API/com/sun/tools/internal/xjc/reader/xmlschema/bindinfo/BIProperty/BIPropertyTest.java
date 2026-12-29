/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty conformance: hierarchy and declared members via reflection.
 * @run main BIPropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BIPropertyTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("concat"), "declares concat");
        check(ms.contains("constantPropertyErrorCheck"), "declares constantPropertyErrorCheck");
        check(ms.contains("createAttributeProperty"), "declares createAttributeProperty");
        check(ms.contains("createContentExtendedMixedReferenceProperty"), "declares createContentExtendedMixedReferenceProperty");
        check(ms.contains("createDummyExtendedMixedReferenceProperty"), "declares createDummyExtendedMixedReferenceProperty");
        check(ms.contains("createElementOrReferenceProperty"), "declares createElementOrReferenceProperty");
        check(ms.contains("createElementProperty"), "declares createElementProperty");
        check(ms.contains("createReferenceProperty"), "declares createReferenceProperty");
        check(ms.contains("createValueProperty"), "declares createValueProperty");
        check(ms.contains("generateElementProperty"), "declares generateElementProperty");
        check(ms.contains("getBaseType"), "declares getBaseType");
        check(ms.contains("getChildren"), "declares getChildren");
        check(ms.contains("getCollectionType"), "declares getCollectionType");
        check(ms.contains("getConv"), "declares getConv");
        check(ms.contains("getCustomization"), "declares getCustomization");
        check(ms.contains("getCustomizations"), "declares getCustomizations");
        check(ms.contains("getDefault"), "declares getDefault");
        check(ms.contains("getJavadoc"), "declares getJavadoc");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOptionalPropertyMode"), "declares getOptionalPropertyMode");
        check(ms.contains("getPropertyName"), "declares getPropertyName");
        check(ms.contains("isConstantProperty"), "declares isConstantProperty");
        check(ms.contains("markAsAcknowledged"), "declares markAsAcknowledged");
        check(ms.contains("setGenerateIsSetMethod"), "declares setGenerateIsSetMethod");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("wrapUp"), "declares wrapUp");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("baseType"), "declares field baseType");
        check(fs.contains("collectionType"), "declares field collectionType");
        check(fs.contains("defaultCustomizationFinder"), "declares field defaultCustomizationFinder");
        check(fs.contains("generateElementProperty"), "declares field generateElementProperty");
        check(fs.contains("generateFailFastSetterMethod"), "declares field generateFailFastSetterMethod");
        check(fs.contains("hasFixedValue"), "declares field hasFixedValue");
        check(fs.contains("isConstantProperty"), "declares field isConstantProperty");
        check(fs.contains("javadoc"), "declares field javadoc");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("optionalProperty"), "declares field optionalProperty");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "org.xml.sax.Locator", "java.lang.String", "java.lang.String", "com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty$BaseTypeBean", "com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.CollectionTypeAttribute", "java.lang.Boolean", "com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.OptionalPropertyMode", "java.lang.Boolean"), "declares ctor(org.xml.sax.Locator,java.lang.String,java.lang.String,com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty$BaseTypeBean,com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.CollectionTypeAttribute,java.lang.Boolean,com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.OptionalPropertyMode,java.lang.Boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
