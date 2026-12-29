/*
 * @test
 * @summary com.sun.tools.javac.code.Types conformance: hierarchy and declared members via reflection.
 * @run main TypesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypesTest {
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
        Class<?> c = load("com.sun.tools.javac.code.Types");
        check(c.getName().equals("com.sun.tools.javac.code.Types"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("adapt"), "declares adapt");
        check(ms.contains("adaptSelf"), "declares adaptSelf");
        check(ms.contains("appendTyparamString"), "declares appendTyparamString");
        check(ms.contains("arraySuperType"), "declares arraySuperType");
        check(ms.contains("asEnclosingSuper"), "declares asEnclosingSuper");
        check(ms.contains("asOuterSuper"), "declares asOuterSuper");
        check(ms.contains("asSub"), "declares asSub");
        check(ms.contains("asSuper"), "declares asSuper");
        check(ms.contains("boxedClass"), "declares boxedClass");
        check(ms.contains("boxedTypeOrType"), "declares boxedTypeOrType");
        check(ms.contains("capture"), "declares capture");
        check(ms.contains("checkUnsafeVarargsConversion"), "declares checkUnsafeVarargsConversion");
        check(ms.contains("classBound"), "declares classBound");
        check(ms.contains("closure"), "declares closure");
        check(ms.contains("closureMin"), "declares closureMin");
        check(ms.contains("compoundMin"), "declares compoundMin");
        check(ms.contains("containedBy"), "declares containedBy");
        check(ms.contains("containsType"), "declares containsType");
        check(ms.contains("containsTypeEquivalent"), "declares containsTypeEquivalent");
        check(ms.contains("covariantReturnType"), "declares covariantReturnType");
        check(ms.contains("createErrorType"), "declares createErrorType");
        check(ms.contains("createMethodTypeWithParameters"), "declares createMethodTypeWithParameters");
        check(ms.contains("createMethodTypeWithReturn"), "declares createMethodTypeWithReturn");
        check(ms.contains("createMethodTypeWithThrown"), "declares createMethodTypeWithThrown");
        check(ms.contains("cvarLowerBound"), "declares cvarLowerBound");
        check(ms.contains("cvarLowerBounds"), "declares cvarLowerBounds");
        check(ms.contains("cvarUpperBound"), "declares cvarUpperBound");
        check(ms.contains("dimensions"), "declares dimensions");
        check(ms.contains("directSupertypes"), "declares directSupertypes");
        check(ms.contains("disjointType"), "declares disjointType");
        check(ms.contains("disjointTypes"), "declares disjointTypes");
        check(ms.contains("elemtype"), "declares elemtype");
        check(ms.contains("elemtypeOrType"), "declares elemtypeOrType");
        check(ms.contains("eraseNotNeeded"), "declares eraseNotNeeded");
        check(ms.contains("erasedSupertypes"), "declares erasedSupertypes");
        check(ms.contains("erasure"), "declares erasure");
        check(ms.contains("erasureRecursive"), "declares erasureRecursive");
        check(ms.contains("findDescriptorSymbol"), "declares findDescriptorSymbol");
        check(ms.contains("findDescriptorType"), "declares findDescriptorType");
        check(ms.contains("firstUnimplementedAbstract"), "declares firstUnimplementedAbstract");
        check(ms.contains("firstUnimplementedAbstractImpl"), "declares firstUnimplementedAbstractImpl");
        check(ms.contains("freshTypeVariables"), "declares freshTypeVariables");
        check(ms.contains("functionalInterfaceBridges"), "declares functionalInterfaceBridges");
        check(ms.contains("getBounds"), "declares getBounds");
        check(ms.contains("getRetention"), "declares getRetention");
        check(ms.contains("giveWarning"), "declares giveWarning");
        check(ms.contains("glb"), "declares glb");
        check(ms.contains("glbFlattened"), "declares glbFlattened");
        check(ms.contains("hasSameArgs"), "declares hasSameArgs");
        check(ms.contains("hasSameBounds"), "declares hasSameBounds");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("implementation"), "declares implementation");
        check(ms.contains("insert"), "declares insert");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("interfaceCandidates"), "declares interfaceCandidates");
        check(ms.contains("interfaces"), "declares interfaces");
        check(ms.contains("intersect"), "declares intersect");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isAssignable"), "declares isAssignable");
        check(ms.contains("isCaptureOf"), "declares isCaptureOf");
        check(ms.contains("isCastable"), "declares isCastable");
        check(ms.contains("isConvertible"), "declares isConvertible");
        check(ms.contains("isDerivedRaw"), "declares isDerivedRaw");
        check(ms.contains("isDerivedRawInternal"), "declares isDerivedRawInternal");
        check(ms.contains("isDirectSuperInterface"), "declares isDirectSuperInterface");
        check(ms.contains("isEqualityComparable"), "declares isEqualityComparable");
        check(ms.contains("isFunctionalInterface"), "declares isFunctionalInterface");
        check(ms.contains("isReifiable"), "declares isReifiable");
        check(ms.contains("isSameAnnotatedType"), "declares isSameAnnotatedType");
        check(ms.contains("isSameType"), "declares isSameType");
        check(ms.contains("isSameTypes"), "declares isSameTypes");
        check(ms.contains("isSameWildcard"), "declares isSameWildcard");
        check(ms.contains("isSignaturePolymorphic"), "declares isSignaturePolymorphic");
        check(ms.contains("isSubSignature"), "declares isSubSignature");
        check(ms.contains("isSubtype"), "declares isSubtype");
        check(ms.contains("isSubtypeNoCapture"), "declares isSubtypeNoCapture");
        check(ms.contains("isSubtypeUnchecked"), "declares isSubtypeUnchecked");
        check(ms.contains("isSubtypeUncheckedInternal"), "declares isSubtypeUncheckedInternal");
        check(ms.contains("isSubtypes"), "declares isSubtypes");
        check(ms.contains("isSubtypesUnchecked"), "declares isSubtypesUnchecked");
        check(ms.contains("isSuperType"), "declares isSuperType");
        check(ms.contains("isUnbounded"), "declares isUnbounded");
        check(ms.contains("lub"), "declares lub");
        check(ms.contains("makeArrayType"), "declares makeArrayType");
        check(ms.contains("makeExtendsWildcard"), "declares makeExtendsWildcard");
        check(ms.contains("makeFunctionalInterfaceClass"), "declares makeFunctionalInterfaceClass");
        check(ms.contains("makeIntersectionType"), "declares makeIntersectionType");
        check(ms.contains("makeSuperWildcard"), "declares makeSuperWildcard");
        check(ms.contains("memberType"), "declares memberType");
        check(ms.contains("membersClosure"), "declares membersClosure");
        check(ms.contains("merge"), "declares merge");
        check(ms.contains("newInstances"), "declares newInstances");
        check(ms.contains("notSoftSubtype"), "declares notSoftSubtype");
        check(ms.contains("overrideEquivalent"), "declares overrideEquivalent");
        check(ms.contains("overridesObjectMethod"), "declares overridesObjectMethod");
        check(ms.contains("pendingBridges"), "declares pendingBridges");
        check(ms.contains("prune"), "declares prune");
        check(ms.contains("rank"), "declares rank");
        check(ms.contains("relaxBound"), "declares relaxBound");
        check(ms.contains("removeWildcards"), "declares removeWildcards");
        check(ms.contains("resultSubtype"), "declares resultSubtype");
        check(ms.contains("returnTypeSubstitutable"), "declares returnTypeSubstitutable");
        check(ms.contains("rewriteQuantifiers"), "declares rewriteQuantifiers");
        check(ms.contains("setBounds"), "declares setBounds");
        check(ms.contains("sideCast"), "declares sideCast");
        check(ms.contains("sideCastFinal"), "declares sideCastFinal");
        check(ms.contains("subst"), "declares subst");
        check(ms.contains("substBound"), "declares substBound");
        check(ms.contains("substBounds"), "declares substBounds");
        check(ms.contains("superClosure"), "declares superClosure");
        check(ms.contains("supertype"), "declares supertype");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typaramsString"), "declares typaramsString");
        check(ms.contains("unboxedType"), "declares unboxedType");
        check(ms.contains("unboxedTypeOrType"), "declares unboxedTypeOrType");
        check(ms.contains("union"), "declares union");
        check(ms.contains("wildLowerBound"), "declares wildLowerBound");
        check(ms.contains("wildUpperBound"), "declares wildUpperBound");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("allowBoxing"), "declares field allowBoxing");
        check(fs.contains("allowCovariantReturns"), "declares field allowCovariantReturns");
        check(fs.contains("allowDefaultMethods"), "declares field allowDefaultMethods");
        check(fs.contains("allowObjectToPrimitiveCast"), "declares field allowObjectToPrimitiveCast");
        check(fs.contains("arraySuperType"), "declares field arraySuperType");
        check(fs.contains("asSub"), "declares field asSub");
        check(fs.contains("asSuper"), "declares field asSuper");
        check(fs.contains("bridgeFilter"), "declares field bridgeFilter");
        check(fs.contains("capturedName"), "declares field capturedName");
        check(fs.contains("chk"), "declares field chk");
        check(fs.contains("classBound"), "declares field classBound");
        check(fs.contains("closureCache"), "declares field closureCache");
        check(fs.contains("containsType"), "declares field containsType");
        check(fs.contains("cvarLowerBoundMapping"), "declares field cvarLowerBoundMapping");
        check(fs.contains("descCache"), "declares field descCache");
        check(fs.contains("diags"), "declares field diags");
        check(fs.contains("directSupertypes"), "declares field directSupertypes");
        check(fs.contains("disjointType"), "declares field disjointType");
        check(fs.contains("elemTypeFun"), "declares field elemTypeFun");
        check(fs.contains("enter"), "declares field enter");
        check(fs.contains("erasure"), "declares field erasure");
        check(fs.contains("erasureFun"), "declares field erasureFun");
        check(fs.contains("erasureRecFun"), "declares field erasureRecFun");
        check(fs.contains("functionDescriptorLookupError"), "declares field functionDescriptorLookupError");
        check(fs.contains("hasSameArgs_nonstrict"), "declares field hasSameArgs_nonstrict");
        check(fs.contains("hasSameArgs_strict"), "declares field hasSameArgs_strict");
        check(fs.contains("hashCode"), "declares field hashCode");
        check(fs.contains("implCache"), "declares field implCache");
        check(fs.contains("interfaces"), "declares field interfaces");
        check(fs.contains("isCastable"), "declares field isCastable");
        check(fs.contains("isDerivedRawCache"), "declares field isDerivedRawCache");
        check(fs.contains("isReifiable"), "declares field isReifiable");
        check(fs.contains("isSameAnnotatedType"), "declares field isSameAnnotatedType");
        check(fs.contains("isSameTypeLoose"), "declares field isSameTypeLoose");
        check(fs.contains("isSameTypeStrict"), "declares field isSameTypeStrict");
        check(fs.contains("isSubtype"), "declares field isSubtype");
        check(fs.contains("isUnbounded"), "declares field isUnbounded");
        check(fs.contains("memberType"), "declares field memberType");
        check(fs.contains("membersCache"), "declares field membersCache");
        check(fs.contains("mergeCache"), "declares field mergeCache");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("methodWithParameters"), "declares field methodWithParameters");
        check(fs.contains("methodWithReturn"), "declares field methodWithReturn");
        check(fs.contains("methodWithThrown"), "declares field methodWithThrown");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("newInstanceFun"), "declares field newInstanceFun");
        check(fs.contains("noWarnings"), "declares field noWarnings");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("supertype"), "declares field supertype");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("typesKey"), "declares field typesKey");
        check(fs.contains("warnStack"), "declares field warnStack");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
