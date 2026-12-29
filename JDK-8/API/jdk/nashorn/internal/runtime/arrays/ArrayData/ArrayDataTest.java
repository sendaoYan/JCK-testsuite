/*
 * @test
 * @summary jdk.nashorn.internal.runtime.arrays.ArrayData conformance: hierarchy and declared members via reflection.
 * @run main ArrayDataTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ArrayDataTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.arrays.ArrayData");
        check(c.getName().equals("jdk.nashorn.internal.runtime.arrays.ArrayData"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("alignUp"), "declares alignUp");
        check(ms.contains("allocate"), "declares allocate");
        check(ms.contains("asArrayOfType"), "declares asArrayOfType");
        check(ms.contains("asObjectArray"), "declares asObjectArray");
        check(ms.contains("canDelete"), "declares canDelete");
        check(ms.contains("computeIteratorKeys"), "declares computeIteratorKeys");
        check(ms.contains("convert"), "declares convert");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("decreaseLength"), "declares decreaseLength");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("ensure"), "declares ensure");
        check(ms.contains("fastSplice"), "declares fastSplice");
        check(ms.contains("findFastCallMethod"), "declares findFastCallMethod");
        check(ms.contains("findFastGetIndexMethod"), "declares findFastGetIndexMethod");
        check(ms.contains("findFastGetMethod"), "declares findFastGetMethod");
        check(ms.contains("findFastSetIndexMethod"), "declares findFastSetIndexMethod");
        check(ms.contains("freeze"), "declares freeze");
        check(ms.contains("getDescriptor"), "declares getDescriptor");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getDoubleOptimistic"), "declares getDoubleOptimistic");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("getIntOptimistic"), "declares getIntOptimistic");
        check(ms.contains("getObject"), "declares getObject");
        check(ms.contains("getOptimisticType"), "declares getOptimisticType");
        check(ms.contains("has"), "declares has");
        check(ms.contains("increaseLength"), "declares increaseLength");
        check(ms.contains("indexIterator"), "declares indexIterator");
        check(ms.contains("initialArray"), "declares initialArray");
        check(ms.contains("invoke"), "declares invoke");
        check(ms.contains("length"), "declares length");
        check(ms.contains("nextIndex"), "declares nextIndex");
        check(ms.contains("nextSize"), "declares nextSize");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("preventExtension"), "declares preventExtension");
        check(ms.contains("push"), "declares push");
        check(ms.contains("safeDelete"), "declares safeDelete");
        check(ms.contains("seal"), "declares seal");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setEmpty"), "declares setEmpty");
        check(ms.contains("setIsLengthNotWritable"), "declares setIsLengthNotWritable");
        check(ms.contains("setLength"), "declares setLength");
        check(ms.contains("shiftLeft"), "declares shiftLeft");
        check(ms.contains("shiftRight"), "declares shiftRight");
        check(ms.contains("shrink"), "declares shrink");
        check(ms.contains("slice"), "declares slice");
        check(ms.contains("throwUnwarranted"), "declares throwUnwarranted");
        check(ms.contains("widestType"), "declares widestType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CHUNK_SIZE"), "declares field CHUNK_SIZE");
        check(fs.contains("EMPTY_ARRAY"), "declares field EMPTY_ARRAY");
        check(fs.contains("THROW_UNWARRANTED"), "declares field THROW_UNWARRANTED");
        check(fs.contains("length"), "declares field length");
        check(hasCtor(c, "long"), "declares ctor(long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
