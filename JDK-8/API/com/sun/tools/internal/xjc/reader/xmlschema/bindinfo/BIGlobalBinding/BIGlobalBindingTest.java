/*
 * @test
 * @summary com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding conformance: hierarchy and declared members via reflection.
 * @run main BIGlobalBindingTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BIGlobalBindingTest {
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
        Class<?> c = load("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding");
        check(c.getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl"), "superclass com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeMappedToTypeSafeEnum"), "declares canBeMappedToTypeSafeEnum");
        check(ms.contains("dispatchGlobalConversions"), "declares dispatchGlobalConversions");
        check(ms.contains("errorCheck"), "declares errorCheck");
        check(ms.contains("getCodeGenerationStrategy"), "declares getCodeGenerationStrategy");
        check(ms.contains("getDefaultEnumMemberSizeCap"), "declares getDefaultEnumMemberSizeCap");
        check(ms.contains("getDefaultProperty"), "declares getDefaultProperty");
        check(ms.contains("getEnumMemberMode"), "declares getEnumMemberMode");
        check(ms.contains("getFlattenClasses"), "declares getFlattenClasses");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSerializable"), "declares getSerializable");
        check(ms.contains("getSuperClass"), "declares getSuperClass");
        check(ms.contains("getSuperInterface"), "declares getSuperInterface");
        check(ms.contains("getUnderscoreBinding"), "declares getUnderscoreBinding");
        check(ms.contains("isChoiceContentPropertyEnabled"), "declares isChoiceContentPropertyEnabled");
        check(ms.contains("isEqual"), "declares isEqual");
        check(ms.contains("isGenerateElementClass"), "declares isGenerateElementClass");
        check(ms.contains("isGenerateMixedExtensions"), "declares isGenerateMixedExtensions");
        check(ms.contains("isJavaNamingConventionEnabled"), "declares isJavaNamingConventionEnabled");
        check(ms.contains("isRestrictionFreshType"), "declares isRestrictionFreshType");
        check(ms.contains("isSimpleMode"), "declares isSimpleMode");
        check(ms.contains("isSimpleTypeSubstitution"), "declares isSimpleTypeSubstitution");
        check(ms.contains("onSetOwner"), "declares onSetOwner");
        check(ms.contains("setGenerateElementPropertyStd"), "declares setGenerateElementPropertyStd");
        check(ms.contains("setGenerateIsSetMethod"), "declares setGenerateIsSetMethod");
        check(ms.contains("setGlobalConversions"), "declares setGlobalConversions");
        check(ms.contains("setGlobalConversions2"), "declares setGlobalConversions2");
        check(ms.contains("setParent"), "declares setParent");
        check(ms.contains("setUnderscoreBinding"), "declares setUnderscoreBinding");
        check(ms.contains("setXjcSerializable"), "declares setXjcSerializable");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NAME"), "declares field NAME");
        check(fs.contains("choiceContentProperty"), "declares field choiceContentProperty");
        check(fs.contains("codeGenerationStrategy"), "declares field codeGenerationStrategy");
        check(fs.contains("collectionType"), "declares field collectionType");
        check(fs.contains("defaultEnumMemberSizeCap"), "declares field defaultEnumMemberSizeCap");
        check(fs.contains("defaultProperty"), "declares field defaultProperty");
        check(fs.contains("enumBaseTypes"), "declares field enumBaseTypes");
        check(fs.contains("fixedAttributeAsConstantProperty"), "declares field fixedAttributeAsConstantProperty");
        check(fs.contains("flattenClasses"), "declares field flattenClasses");
        check(fs.contains("generateElementClass"), "declares field generateElementClass");
        check(fs.contains("generateElementProperty"), "declares field generateElementProperty");
        check(fs.contains("generateEnumMemberName"), "declares field generateEnumMemberName");
        check(fs.contains("generateMixedExtensions"), "declares field generateMixedExtensions");
        check(fs.contains("globalConversions"), "declares field globalConversions");
        check(fs.contains("isJavaNamingConventionEnabled"), "declares field isJavaNamingConventionEnabled");
        check(fs.contains("nameConverter"), "declares field nameConverter");
        check(fs.contains("noMarshaller"), "declares field noMarshaller");
        check(fs.contains("noUnmarshaller"), "declares field noUnmarshaller");
        check(fs.contains("noValidatingUnmarshaller"), "declares field noValidatingUnmarshaller");
        check(fs.contains("noValidator"), "declares field noValidator");
        check(fs.contains("optionalProperty"), "declares field optionalProperty");
        check(fs.contains("serializable"), "declares field serializable");
        check(fs.contains("simpleMode"), "declares field simpleMode");
        check(fs.contains("simpleTypeSubstitution"), "declares field simpleTypeSubstitution");
        check(fs.contains("superClass"), "declares field superClass");
        check(fs.contains("superInterface"), "declares field superInterface");
        check(fs.contains("treatRestrictionLikeNewType"), "declares field treatRestrictionLikeNewType");
        check(fs.contains("typeSubstitution"), "declares field typeSubstitution");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
