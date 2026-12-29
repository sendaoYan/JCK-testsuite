/*
 * @test
 * @summary jdk.nashorn.internal.runtime.arrays.TypedArrayData conformance: hierarchy and declared members via reflection.
 * @run main TypedArrayDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypedArrayDataTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.arrays.TypedArrayData");
        check(c.getName().equals("jdk.nashorn.internal.runtime.arrays.TypedArrayData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.arrays.ContinuousArrayData"), "superclass jdk.nashorn.internal.runtime.arrays.ContinuousArrayData");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asObjectArray"), "declares asObjectArray");
        check(ms.contains("canDelete"), "declares canDelete");
        check(ms.contains("convert"), "declares convert");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("ensure"), "declares ensure");
        check(ms.contains("findFastGetIndexMethod"), "declares findFastGetIndexMethod");
        check(ms.contains("findFastSetIndexMethod"), "declares findFastSetIndexMethod");
        check(ms.contains("getContinuousElementSetter"), "declares getContinuousElementSetter");
        check(ms.contains("getElementGetter"), "declares getElementGetter");
        check(ms.contains("getElementLength"), "declares getElementLength");
        check(ms.contains("getElementSetter"), "declares getElementSetter");
        check(ms.contains("getGetElem"), "declares getGetElem");
        check(ms.contains("getSetElem"), "declares getSetElem");
        check(ms.contains("has"), "declares has");
        check(ms.contains("isClamped"), "declares isClamped");
        check(ms.contains("isUnsigned"), "declares isUnsigned");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("shiftLeft"), "declares shiftLeft");
        check(ms.contains("shiftRight"), "declares shiftRight");
        check(ms.contains("shrink"), "declares shrink");
        check(ms.contains("slice"), "declares slice");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("nb"), "declares field nb");
        check(hasCtor(c, "java.nio.Buffer", "int"), "declares ctor(java.nio.Buffer,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
