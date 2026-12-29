/*
 * @test
 * @summary com.sun.tools.javac.code.Source conformance: hierarchy and declared members via reflection.
 * @run main SourceTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SourceTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Source");
        check(c.getName().equals("com.sun.tools.javac.code.Source"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addBridges"), "declares addBridges");
        check(ms.contains("allowAnnotations"), "declares allowAnnotations");
        check(ms.contains("allowAnnotationsAfterTypeParams"), "declares allowAnnotationsAfterTypeParams");
        check(ms.contains("allowAnonOuterThis"), "declares allowAnonOuterThis");
        check(ms.contains("allowAsserts"), "declares allowAsserts");
        check(ms.contains("allowBinaryLiterals"), "declares allowBinaryLiterals");
        check(ms.contains("allowBoxing"), "declares allowBoxing");
        check(ms.contains("allowCovariantReturns"), "declares allowCovariantReturns");
        check(ms.contains("allowDefaultMethods"), "declares allowDefaultMethods");
        check(ms.contains("allowDiamond"), "declares allowDiamond");
        check(ms.contains("allowEffectivelyFinalInInnerClasses"), "declares allowEffectivelyFinalInInnerClasses");
        check(ms.contains("allowEncodingErrors"), "declares allowEncodingErrors");
        check(ms.contains("allowEnums"), "declares allowEnums");
        check(ms.contains("allowForeach"), "declares allowForeach");
        check(ms.contains("allowFunctionalInterfaceMostSpecific"), "declares allowFunctionalInterfaceMostSpecific");
        check(ms.contains("allowGenerics"), "declares allowGenerics");
        check(ms.contains("allowGraphInference"), "declares allowGraphInference");
        check(ms.contains("allowHexFloats"), "declares allowHexFloats");
        check(ms.contains("allowImprovedCatchAnalysis"), "declares allowImprovedCatchAnalysis");
        check(ms.contains("allowImprovedRethrowAnalysis"), "declares allowImprovedRethrowAnalysis");
        check(ms.contains("allowIntersectionTypesInCast"), "declares allowIntersectionTypesInCast");
        check(ms.contains("allowLambda"), "declares allowLambda");
        check(ms.contains("allowMethodReferences"), "declares allowMethodReferences");
        check(ms.contains("allowMulticatch"), "declares allowMulticatch");
        check(ms.contains("allowObjectToPrimitiveCast"), "declares allowObjectToPrimitiveCast");
        check(ms.contains("allowPoly"), "declares allowPoly");
        check(ms.contains("allowPostApplicabilityVarargsAccessCheck"), "declares allowPostApplicabilityVarargsAccessCheck");
        check(ms.contains("allowRepeatedAnnotations"), "declares allowRepeatedAnnotations");
        check(ms.contains("allowSimplifiedVarargs"), "declares allowSimplifiedVarargs");
        check(ms.contains("allowStaticImport"), "declares allowStaticImport");
        check(ms.contains("allowStaticInterfaceMethods"), "declares allowStaticInterfaceMethods");
        check(ms.contains("allowStrictMethodClashCheck"), "declares allowStrictMethodClashCheck");
        check(ms.contains("allowStringsInSwitch"), "declares allowStringsInSwitch");
        check(ms.contains("allowTryWithResources"), "declares allowTryWithResources");
        check(ms.contains("allowTypeAnnotations"), "declares allowTypeAnnotations");
        check(ms.contains("allowUnderscoresInLiterals"), "declares allowUnderscoresInLiterals");
        check(ms.contains("allowVarargs"), "declares allowVarargs");
        check(ms.contains("enforceMandatoryWarnings"), "declares enforceMandatoryWarnings");
        check(ms.contains("enforceThisDotInit"), "declares enforceThisDotInit");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("lookup"), "declares lookup");
        check(ms.contains("requiredTarget"), "declares requiredTarget");
        check(ms.contains("toSourceVersion"), "declares toSourceVersion");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("JDK1_2"), "declares field JDK1_2");
        check(fs.contains("JDK1_3"), "declares field JDK1_3");
        check(fs.contains("JDK1_4"), "declares field JDK1_4");
        check(fs.contains("JDK1_5"), "declares field JDK1_5");
        check(fs.contains("JDK1_6"), "declares field JDK1_6");
        check(fs.contains("JDK1_7"), "declares field JDK1_7");
        check(fs.contains("JDK1_8"), "declares field JDK1_8");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("sourceKey"), "declares field sourceKey");
        check(fs.contains("tab"), "declares field tab");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.String"), "declares ctor(java.lang.String,int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
