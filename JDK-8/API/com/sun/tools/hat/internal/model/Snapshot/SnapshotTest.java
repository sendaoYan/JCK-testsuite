/*
 * @test
 * @summary com.sun.tools.hat.internal.model.Snapshot conformance: hierarchy and declared members via reflection.
 * @run main SnapshotTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SnapshotTest {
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
        Class<?> c = load("com.sun.tools.hat.internal.model.Snapshot");
        check(c.getName().equals("com.sun.tools.hat.internal.model.Snapshot"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addClass"), "declares addClass");
        check(ms.contains("addFakeClass"), "declares addFakeClass");
        check(ms.contains("addFakeInstanceClass"), "declares addFakeInstanceClass");
        check(ms.contains("addHeapObject"), "declares addHeapObject");
        check(ms.contains("addReferenceFromRoot"), "declares addReferenceFromRoot");
        check(ms.contains("addRoot"), "declares addRoot");
        check(ms.contains("calculateReferencesToObjects"), "declares calculateReferencesToObjects");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("findThing"), "declares findThing");
        check(ms.contains("getArrayClass"), "declares getArrayClass");
        check(ms.contains("getClasses"), "declares getClasses");
        check(ms.contains("getClassesArray"), "declares getClassesArray");
        check(ms.contains("getFinalizerObjects"), "declares getFinalizerObjects");
        check(ms.contains("getHasNewSet"), "declares getHasNewSet");
        check(ms.contains("getIdentifierSize"), "declares getIdentifierSize");
        check(ms.contains("getJavaLangClass"), "declares getJavaLangClass");
        check(ms.contains("getJavaLangClassLoader"), "declares getJavaLangClassLoader");
        check(ms.contains("getJavaLangString"), "declares getJavaLangString");
        check(ms.contains("getMinimumObjectSize"), "declares getMinimumObjectSize");
        check(ms.contains("getNullThing"), "declares getNullThing");
        check(ms.contains("getOtherArrayType"), "declares getOtherArrayType");
        check(ms.contains("getReachableExcludes"), "declares getReachableExcludes");
        check(ms.contains("getReadBuffer"), "declares getReadBuffer");
        check(ms.contains("getReferentFieldIndex"), "declares getReferentFieldIndex");
        check(ms.contains("getRoot"), "declares getRoot");
        check(ms.contains("getRootAt"), "declares getRootAt");
        check(ms.contains("getRoots"), "declares getRoots");
        check(ms.contains("getRootsArray"), "declares getRootsArray");
        check(ms.contains("getSiteTrace"), "declares getSiteTrace");
        check(ms.contains("getThings"), "declares getThings");
        check(ms.contains("getUnresolvedObjectsOK"), "declares getUnresolvedObjectsOK");
        check(ms.contains("getWeakReferenceClass"), "declares getWeakReferenceClass");
        check(ms.contains("initNewObjects"), "declares initNewObjects");
        check(ms.contains("initSiteTraces"), "declares initSiteTraces");
        check(ms.contains("isNew"), "declares isNew");
        check(ms.contains("isNewStyleArrayClass"), "declares isNewStyleArrayClass");
        check(ms.contains("makeId"), "declares makeId");
        check(ms.contains("markNewRelativeTo"), "declares markNewRelativeTo");
        check(ms.contains("putInClassesMap"), "declares putInClassesMap");
        check(ms.contains("resolve"), "declares resolve");
        check(ms.contains("rootsetReferencesTo"), "declares rootsetReferencesTo");
        check(ms.contains("setIdentifierSize"), "declares setIdentifierSize");
        check(ms.contains("setNew"), "declares setNew");
        check(ms.contains("setNewStyleArrayClass"), "declares setNewStyleArrayClass");
        check(ms.contains("setReachableExcludes"), "declares setReachableExcludes");
        check(ms.contains("setSiteTrace"), "declares setSiteTrace");
        check(ms.contains("setUnresolvedObjectsOK"), "declares setUnresolvedObjectsOK");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DOT_LIMIT"), "declares field DOT_LIMIT");
        check(fs.contains("EMPTY_BYTE_ARRAY"), "declares field EMPTY_BYTE_ARRAY");
        check(fs.contains("EMPTY_FIELD_ARRAY"), "declares field EMPTY_FIELD_ARRAY");
        check(fs.contains("EMPTY_STATIC_ARRAY"), "declares field EMPTY_STATIC_ARRAY");
        check(fs.contains("SMALL_ID_MASK"), "declares field SMALL_ID_MASK");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("fakeClasses"), "declares field fakeClasses");
        check(fs.contains("finalizablesCache"), "declares field finalizablesCache");
        check(fs.contains("hasNewSet"), "declares field hasNewSet");
        check(fs.contains("heapObjects"), "declares field heapObjects");
        check(fs.contains("identifierSize"), "declares field identifierSize");
        check(fs.contains("javaLangClass"), "declares field javaLangClass");
        check(fs.contains("javaLangClassLoader"), "declares field javaLangClassLoader");
        check(fs.contains("javaLangString"), "declares field javaLangString");
        check(fs.contains("minimumObjectSize"), "declares field minimumObjectSize");
        check(fs.contains("newObjects"), "declares field newObjects");
        check(fs.contains("newStyleArrayClass"), "declares field newStyleArrayClass");
        check(fs.contains("nullThing"), "declares field nullThing");
        check(fs.contains("otherArrayType"), "declares field otherArrayType");
        check(fs.contains("reachableExcludes"), "declares field reachableExcludes");
        check(fs.contains("readBuf"), "declares field readBuf");
        check(fs.contains("referentFieldIndex"), "declares field referentFieldIndex");
        check(fs.contains("roots"), "declares field roots");
        check(fs.contains("rootsMap"), "declares field rootsMap");
        check(fs.contains("siteTraces"), "declares field siteTraces");
        check(fs.contains("unresolvedObjectsOK"), "declares field unresolvedObjectsOK");
        check(fs.contains("weakReferenceClass"), "declares field weakReferenceClass");
        check(hasCtor(c, "com.sun.tools.hat.internal.parser.ReadBuffer"), "declares ctor(com.sun.tools.hat.internal.parser.ReadBuffer)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
