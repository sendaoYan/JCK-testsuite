/*
 * @test
 * @summary sun.jvm.hotspot.oops.Klass conformance: hierarchy and declared members via reflection.
 * @run main KlassTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KlassTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Klass");
        check(c.getName().equals("sun.jvm.hotspot.oops.Klass"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Metadata"), "superclass sun.jvm.hotspot.oops.Metadata");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("arrayKlass"), "declares arrayKlass");
        check(ms.contains("arrayKlassImpl"), "declares arrayKlassImpl");
        check(ms.contains("arrayKlassOrNull"), "declares arrayKlassOrNull");
        check(ms.contains("computeModifierFlags"), "declares computeModifierFlags");
        check(ms.contains("computeSubtypeOf"), "declares computeSubtypeOf");
        check(ms.contains("getAccessFlags"), "declares getAccessFlags");
        check(ms.contains("getAccessFlagsObj"), "declares getAccessFlagsObj");
        check(ms.contains("getClassModifiers"), "declares getClassModifiers");
        check(ms.contains("getClassStatus"), "declares getClassStatus");
        check(ms.contains("getJavaMirror"), "declares getJavaMirror");
        check(ms.contains("getJavaSuper"), "declares getJavaSuper");
        check(ms.contains("getLayoutHelper"), "declares getLayoutHelper");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNextSiblingKlass"), "declares getNextSiblingKlass");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("getSubklassKlass"), "declares getSubklassKlass");
        check(ms.contains("getSuper"), "declares getSuper");
        check(ms.contains("getSymbol"), "declares getSymbol");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("hasFinalizer"), "declares hasFinalizer");
        check(ms.contains("hasMirandaMethods"), "declares hasMirandaMethods");
        check(ms.contains("hasVanillaConstructor"), "declares hasVanillaConstructor");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isAbstract"), "declares isAbstract");
        check(ms.contains("isCloneable"), "declares isCloneable");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isInterface"), "declares isInterface");
        check(ms.contains("isKlass"), "declares isKlass");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isSubclassOf"), "declares isSubclassOf");
        check(ms.contains("isSubtypeOf"), "declares isSubtypeOf");
        check(ms.contains("isSuper"), "declares isSuper");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("lca"), "declares lca");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("signature"), "declares signature");
        check(ms.contains("traceID"), "declares traceID");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LH_ARRAY_TAG_OBJ_VALUE"), "declares field LH_ARRAY_TAG_OBJ_VALUE");
        check(fs.contains("LH_ARRAY_TAG_SHIFT"), "declares field LH_ARRAY_TAG_SHIFT");
        check(fs.contains("LH_ARRAY_TAG_TYPE_VALUE"), "declares field LH_ARRAY_TAG_TYPE_VALUE");
        check(fs.contains("LH_ELEMENT_TYPE_SHIFT"), "declares field LH_ELEMENT_TYPE_SHIFT");
        check(fs.contains("LH_HEADER_SIZE_SHIFT"), "declares field LH_HEADER_SIZE_SHIFT");
        check(fs.contains("LH_INSTANCE_SLOW_PATH_BIT"), "declares field LH_INSTANCE_SLOW_PATH_BIT");
        check(fs.contains("LH_LOG2_ELEMENT_SIZE_SHIFT"), "declares field LH_LOG2_ELEMENT_SIZE_SHIFT");
        check(fs.contains("accessFlags"), "declares field accessFlags");
        check(fs.contains("javaMirror"), "declares field javaMirror");
        check(fs.contains("layoutHelper"), "declares field layoutHelper");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nextSibling"), "declares field nextSibling");
        check(fs.contains("subklass"), "declares field subklass");
        check(fs.contains("superField"), "declares field superField");
        check(fs.contains("traceIDField"), "declares field traceIDField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
