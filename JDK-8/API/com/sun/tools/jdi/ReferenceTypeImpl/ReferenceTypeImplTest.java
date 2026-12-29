/*
 * @test
 * @summary com.sun.tools.jdi.ReferenceTypeImpl conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("com.sun.tools.jdi.ReferenceTypeImpl");
        check(c.getName().equals("com.sun.tools.jdi.ReferenceTypeImpl"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.jdi.TypeImpl"), "superclass com.sun.tools.jdi.TypeImpl");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.jdi.ReferenceType"), "implements com.sun.jdi.ReferenceType");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAllFields"), "declares addAllFields");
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
        check(ms.contains("classLoader"), "declares classLoader");
        check(ms.contains("classObject"), "declares classObject");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("constantPool"), "declares constantPool");
        check(ms.contains("constantPoolCount"), "declares constantPoolCount");
        check(ms.contains("decodeStatus"), "declares decodeStatus");
        check(ms.contains("defaultStratum"), "declares defaultStratum");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("failedToInitialize"), "declares failedToInitialize");
        check(ms.contains("fieldByName"), "declares fieldByName");
        check(ms.contains("fields"), "declares fields");
        check(ms.contains("findType"), "declares findType");
        check(ms.contains("genericSignature"), "declares genericSignature");
        check(ms.contains("getClassFileVersion"), "declares getClassFileVersion");
        check(ms.contains("getConstantPoolInfo"), "declares getConstantPoolInfo");
        check(ms.contains("getFieldMirror"), "declares getFieldMirror");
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
        check(ms.contains("isOneDimensionalPrimitiveArray"), "declares isOneDimensionalPrimitiveArray");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrepared"), "declares isPrepared");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isVerified"), "declares isVerified");
        check(ms.contains("loaderString"), "declares loaderString");
        check(ms.contains("locationsOfLine"), "declares locationsOfLine");
        check(ms.contains("majorVersion"), "declares majorVersion");
        check(ms.contains("markPrepared"), "declares markPrepared");
        check(ms.contains("methods"), "declares methods");
        check(ms.contains("methods1_4"), "declares methods1_4");
        check(ms.contains("methodsByName"), "declares methodsByName");
        check(ms.contains("minorVersion"), "declares minorVersion");
        check(ms.contains("modifiers"), "declares modifiers");
        check(ms.contains("nestedTypes"), "declares nestedTypes");
        check(ms.contains("noticeRedefineClass"), "declares noticeRedefineClass");
        check(ms.contains("ref"), "declares ref");
        check(ms.contains("setGenericSignature"), "declares setGenericSignature");
        check(ms.contains("setSignature"), "declares setSignature");
        check(ms.contains("setStatus"), "declares setStatus");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("sourceDebugExtension"), "declares sourceDebugExtension");
        check(ms.contains("sourceDebugExtensionInfo"), "declares sourceDebugExtensionInfo");
        check(ms.contains("sourceName"), "declares sourceName");
        check(ms.contains("sourceNames"), "declares sourceNames");
        check(ms.contains("sourcePaths"), "declares sourcePaths");
        check(ms.contains("stratum"), "declares stratum");
        check(ms.contains("updateStatus"), "declares updateStatus");
        check(ms.contains("validateFieldAccess"), "declares validateFieldAccess");
        check(ms.contains("validateFieldSet"), "declares validateFieldSet");
        check(ms.contains("visibleFields"), "declares visibleFields");
        check(ms.contains("visibleMethods"), "declares visibleMethods");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ABSENT_BASE_SOURCE_NAME"), "declares field ABSENT_BASE_SOURCE_NAME");
        check(fs.contains("INITIALIZED_OR_FAILED"), "declares field INITIALIZED_OR_FAILED");
        check(fs.contains("NO_SDE_INFO_MARK"), "declares field NO_SDE_INFO_MARK");
        check(fs.contains("baseSourceDir"), "declares field baseSourceDir");
        check(fs.contains("baseSourceName"), "declares field baseSourceName");
        check(fs.contains("baseSourcePath"), "declares field baseSourcePath");
        check(fs.contains("classLoader"), "declares field classLoader");
        check(fs.contains("classObject"), "declares field classObject");
        check(fs.contains("constanPoolCount"), "declares field constanPoolCount");
        check(fs.contains("constantPoolBytes"), "declares field constantPoolBytes");
        check(fs.contains("constantPoolBytesRef"), "declares field constantPoolBytesRef");
        check(fs.contains("constantPoolInfoGotten"), "declares field constantPoolInfoGotten");
        check(fs.contains("fieldsRef"), "declares field fieldsRef");
        check(fs.contains("genericSignature"), "declares field genericSignature");
        check(fs.contains("genericSignatureGotten"), "declares field genericSignatureGotten");
        check(fs.contains("isClassLoaderCached"), "declares field isClassLoaderCached");
        check(fs.contains("isPrepared"), "declares field isPrepared");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("methodsRef"), "declares field methodsRef");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("modifiers"), "declares field modifiers");
        check(fs.contains("ref"), "declares field ref");
        check(fs.contains("sdeRef"), "declares field sdeRef");
        check(fs.contains("signature"), "declares field signature");
        check(fs.contains("status"), "declares field status");
        check(fs.contains("versionNumberGotten"), "declares field versionNumberGotten");
        check(hasCtor(c, "com.sun.jdi.VirtualMachine", "long"), "declares ctor(com.sun.jdi.VirtualMachine,long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
