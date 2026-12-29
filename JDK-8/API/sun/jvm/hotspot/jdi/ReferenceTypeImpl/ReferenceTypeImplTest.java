/*
 * @test
 * @summary sun.jvm.hotspot.jdi.ReferenceTypeImpl conformance: hierarchy and declared members via reflection.
 * @run main ReferenceTypeImplTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ReferenceTypeImplTest {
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
        Class<?> c = load("sun.jvm.hotspot.jdi.ReferenceTypeImpl");
        check(c.getName().equals("sun.jvm.hotspot.jdi.ReferenceTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.jdi.TypeImpl"), "superclass sun.jvm.hotspot.jdi.TypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ReferenceType"), "implements com.sun.jdi.ReferenceType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addToMethodMap"), "declares addToMethodMap");
        check(ms.contains("addVisibleFields"), "declares addVisibleFields");
        check(ms.contains("addVisibleMethods"), "declares addVisibleMethods");
        check(ms.contains("allFields"), "declares allFields");
        check(ms.contains("allLineLocations"), "declares allLineLocations");
        check(ms.contains("allMethods"), "declares allMethods");
        check(ms.contains("availableStrata"), "declares availableStrata");
        check(ms.contains("baseSourceDir"), "declares baseSourceDir");
        check(ms.contains("baseSourceName"), "declares baseSourceName");
        check(ms.contains("baseSourcePath"), "declares baseSourcePath");
        check(ms.contains("checkPrepared"), "declares checkPrepared");
        check(ms.contains("classLoader"), "declares classLoader");
        check(ms.contains("classObject"), "declares classObject");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("constantPool"), "declares constantPool");
        check(ms.contains("constantPoolCount"), "declares constantPoolCount");
        check(ms.contains("defaultStratum"), "declares defaultStratum");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("failedToInitialize"), "declares failedToInitialize");
        check(ms.contains("fieldByName"), "declares fieldByName");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("getAllMethods"), "declares getAllMethods");
        check(ms.contains("getInterfaces"), "declares getInterfaces");
        check(ms.contains("getMethodMirror"), "declares getMethodMirror");
        check(ms.contains("getModifiers"), "declares getModifiers");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("getValues"), "declares getValues");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("indexOf"), "declares indexOf");
        check(ms.contains("inheritedTypes"), "declares inheritedTypes");
        check(ms.contains("instances"), "declares instances");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isAssignableFrom"), "declares isAssignableFrom");
        check(ms.contains("isAssignableTo"), "declares isAssignableTo");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInitialized"), "declares isInitialized");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrepared"), "declares isPrepared");
        check(ms.contains("isPrimitiveArray"), "declares isPrimitiveArray");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isThrowableBacktraceField"), "declares isThrowableBacktraceField");
        check(ms.contains("isVerified"), "declares isVerified");
        check(ms.contains("jjstr"), "declares jjstr");
        check(ms.contains("loaderString"), "declares loaderString");
        check(ms.contains("locationsOfLine"), "declares locationsOfLine");
        check(ms.contains("majorVersion"), "declares majorVersion");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("methodsByName"), "declares methodsByName");
        check(ms.contains("minorVersion"), "declares minorVersion");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("nestedTypes"), "declares nestedTypes");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("sourceDebugExtension"), "declares sourceDebugExtension");
        check(ms.contains("sourceDebugExtensionInfo"), "declares sourceDebugExtensionInfo");
        check(ms.contains("sourceName"), "declares sourceName");
        check(ms.contains("sourceNames"), "declares sourceNames");
        check(ms.contains("sourcePaths"), "declares sourcePaths");
        check(ms.contains("stratum"), "declares stratum");
        check(ms.contains("typeNameAsSymbol"), "declares typeNameAsSymbol");
        check(ms.contains("uniqueID"), "declares uniqueID");
        check(ms.contains("validateFieldAccess"), "declares validateFieldAccess");
        check(ms.contains("visibleFields"), "declares visibleFields");
        check(ms.contains("visibleMethods"), "declares visibleMethods");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("NO_SDE_INFO_MARK"), "declares field NO_SDE_INFO_MARK");
        check(fs.contains("allFieldsCache"), "declares field allFieldsCache");
        check(fs.contains("allMethodsCache"), "declares field allMethodsCache");
        check(fs.contains("fieldsCache"), "declares field fieldsCache");
        check(fs.contains("methodInvokesCache"), "declares field methodInvokesCache");
        check(fs.contains("methodsCache"), "declares field methodsCache");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("nestedTypesCache"), "declares field nestedTypesCache");
        check(fs.contains("prev"), "declares field prev");
        check(fs.contains("saKlass"), "declares field saKlass");
        check(fs.contains("sdeRef"), "declares field sdeRef");
        check(fs.contains("signature"), "declares field signature");
        check(fs.contains("typeNameSymbol"), "declares field typeNameSymbol");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "sun.jvm.hotspot.oops.Klass"), "declares ctor(com.sun.jdi.VirtualMachine,sun.jvm.hotspot.oops.Klass)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
