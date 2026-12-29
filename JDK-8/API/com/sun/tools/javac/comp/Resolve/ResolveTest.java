/*
 * @test
 * @summary com.sun.tools.javac.comp.Resolve conformance: hierarchy and declared members via reflection.
 * @run main ResolveTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ResolveTest {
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
        Class<?> c = load("com.sun.tools.javac.comp.Resolve");
        check(c.getName().equals("com.sun.tools.javac.comp.Resolve"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accessBase"), "declares accessBase");
        check(ms.contains("accessInternal"), "declares accessInternal");
        check(ms.contains("accessMethod"), "declares accessMethod");
        check(ms.contains("adjustArgs"), "declares adjustArgs");
        check(ms.contains("ambiguityError"), "declares ambiguityError");
        check(ms.contains("canIgnore"), "declares canIgnore");
        check(ms.contains("checkAccessibleType"), "declares checkAccessibleType");
        check(ms.contains("checkMethod"), "declares checkMethod");
        check(ms.contains("checkNonAbstract"), "declares checkNonAbstract");
        check(ms.contains("choose"), "declares choose");
        check(ms.contains("dummyArgs"), "declares dummyArgs");
        check(ms.contains("findConstructor"), "declares findConstructor");
        check(ms.contains("findDiamond"), "declares findDiamond");
        check(ms.contains("findField"), "declares findField");
        check(ms.contains("findFun"), "declares findFun");
        check(ms.contains("findGlobalType"), "declares findGlobalType");
        check(ms.contains("findIdent"), "declares findIdent");
        check(ms.contains("findIdentInPackage"), "declares findIdentInPackage");
        check(ms.contains("findIdentInType"), "declares findIdentInType");
        check(ms.contains("findImmediateMemberType"), "declares findImmediateMemberType");
        check(ms.contains("findInheritedMemberType"), "declares findInheritedMemberType");
        check(ms.contains("findMemberType"), "declares findMemberType");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("findMethodInScope"), "declares findMethodInScope");
        check(ms.contains("findPolymorphicSignatureInstance"), "declares findPolymorphicSignatureInstance");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("findTypeVar"), "declares findTypeVar");
        check(ms.contains("findVar"), "declares findVar");
        check(ms.contains("getMemberReference"), "declares getMemberReference");
        check(ms.contains("getVerboseApplicableCandidateDiag"), "declares getVerboseApplicableCandidateDiag");
        check(ms.contains("getVerboseInapplicableCandidateDiag"), "declares getVerboseInapplicableCandidateDiag");
        check(ms.contains("hasAnotherApplicableMethod"), "declares hasAnotherApplicableMethod");
        check(ms.contains("hasEnclosingInstance"), "declares hasEnclosingInstance");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("instantiate"), "declares instantiate");
        check(ms.contains("isAccessible"), "declares isAccessible");
        check(ms.contains("isInitializer"), "declares isInitializer");
        check(ms.contains("isInnerSubClass"), "declares isInnerSubClass");
        check(ms.contains("isProtectedAccessible"), "declares isProtectedAccessible");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("logAccessErrorInternal"), "declares logAccessErrorInternal");
        check(ms.contains("logResolveError"), "declares logResolveError");
        check(ms.contains("lookupMethod"), "declares lookupMethod");
        check(ms.contains("lookupSuccess"), "declares lookupSuccess");
        check(ms.contains("makeReferenceLookupHelper"), "declares makeReferenceLookupHelper");
        check(ms.contains("methodArguments"), "declares methodArguments");
        check(ms.contains("mostSpecific"), "declares mostSpecific");
        check(ms.contains("mostSpecificReturnType"), "declares mostSpecificReturnType");
        check(ms.contains("notOverriddenIn"), "declares notOverriddenIn");
        check(ms.contains("printscopes"), "declares printscopes");
        check(ms.contains("pruneInterfaces"), "declares pruneInterfaces");
        check(ms.contains("rawInstantiate"), "declares rawInstantiate");
        check(ms.contains("reportDependence"), "declares reportDependence");
        check(ms.contains("reportVerboseResolutionDiagnostic"), "declares reportVerboseResolutionDiagnostic");
        check(ms.contains("resolveBinaryOperator"), "declares resolveBinaryOperator");
        check(ms.contains("resolveConstructor"), "declares resolveConstructor");
        check(ms.contains("resolveDiamond"), "declares resolveDiamond");
        check(ms.contains("resolveIdent"), "declares resolveIdent");
        check(ms.contains("resolveImplicitThis"), "declares resolveImplicitThis");
        check(ms.contains("resolveInternalConstructor"), "declares resolveInternalConstructor");
        check(ms.contains("resolveInternalField"), "declares resolveInternalField");
        check(ms.contains("resolveInternalMethod"), "declares resolveInternalMethod");
        check(ms.contains("resolveMemberReference"), "declares resolveMemberReference");
        check(ms.contains("resolveMemberReferenceByArity"), "declares resolveMemberReferenceByArity");
        check(ms.contains("resolveMethod"), "declares resolveMethod");
        check(ms.contains("resolveOperator"), "declares resolveOperator");
        check(ms.contains("resolveQualifiedMethod"), "declares resolveQualifiedMethod");
        check(ms.contains("resolveSelf"), "declares resolveSelf");
        check(ms.contains("resolveSelfContaining"), "declares resolveSelfContaining");
        check(ms.contains("resolveSelfContainingInternal"), "declares resolveSelfContainingInternal");
        check(ms.contains("resolveUnaryOperator"), "declares resolveUnaryOperator");
        check(ms.contains("selectBest"), "declares selectBest");
        check(ms.contains("signatureMoreSpecific"), "declares signatureMoreSpecific");
        check(ms.contains("superclasses"), "declares superclasses");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessibilityChecker"), "declares field accessibilityChecker");
        check(fs.contains("allowFunctionalInterfaceMostSpecific"), "declares field allowFunctionalInterfaceMostSpecific");
        check(fs.contains("allowMethodHandles"), "declares field allowMethodHandles");
        check(fs.contains("arityMethodCheck"), "declares field arityMethodCheck");
        check(fs.contains("attr"), "declares field attr");
        check(fs.contains("basicLogResolveHelper"), "declares field basicLogResolveHelper");
        check(fs.contains("boxingEnabled"), "declares field boxingEnabled");
        check(fs.contains("checkVarargsAccessAfterResolution"), "declares field checkVarargsAccessAfterResolution");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("compactMethodDiags"), "declares field compactMethodDiags");
        check(fs.contains("currentResolutionContext"), "declares field currentResolutionContext");
        check(fs.contains("debugResolve"), "declares field debugResolve");
        check(fs.contains("deferredAttr"), "declares field deferredAttr");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("inapplicableMethodException"), "declares field inapplicableMethodException");
        check(fs.contains("infer"), "declares field infer");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("methodLogResolveHelper"), "declares field methodLogResolveHelper");
        check(fs.contains("methodNotFound"), "declares field methodNotFound");
        check(fs.contains("methodResolutionSteps"), "declares field methodResolutionSteps");
        check(fs.contains("methodWithCorrectStaticnessNotFound"), "declares field methodWithCorrectStaticnessNotFound");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("nilMethodCheck"), "declares field nilMethodCheck");
        check(fs.contains("noArgs"), "declares field noArgs");
        check(fs.contains("noteWarner"), "declares field noteWarner");
        check(fs.contains("polymorphicSignatureScope"), "declares field polymorphicSignatureScope");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("resolveKey"), "declares field resolveKey");
        check(fs.contains("resolveMethodCheck"), "declares field resolveMethodCheck");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("treeinfo"), "declares field treeinfo");
        check(fs.contains("typeNotFound"), "declares field typeNotFound");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("varNotFound"), "declares field varNotFound");
        check(fs.contains("varargsEnabled"), "declares field varargsEnabled");
        check(fs.contains("verboseResolutionMode"), "declares field verboseResolutionMode");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
