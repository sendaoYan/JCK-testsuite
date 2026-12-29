/*
 * @test
 * @summary jdk.nashorn.internal.runtime.RewriteException conformance: hierarchy and declared members via reflection.
 * @run main RewriteExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class RewriteExceptionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.RewriteException");
        check(c.getName().equals("jdk.nashorn.internal.runtime.RewriteException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Exception"), "superclass java.lang.Exception");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("assertArrayLength"), "declares assertArrayLength");
        check(ms.contains("create"), "declares create");
        check(ms.contains("getByteCodeSlots"), "declares getByteCodeSlots");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getMessageShort"), "declares getMessageShort");
        check(ms.contains("getPreviousContinuationEntryPoints"), "declares getPreviousContinuationEntryPoints");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getReturnValueDestructive"), "declares getReturnValueDestructive");
        check(ms.contains("getReturnValueNonDestructive"), "declares getReturnValueNonDestructive");
        check(ms.contains("getRuntimeScope"), "declares getRuntimeScope");
        check(ms.contains("getUOE"), "declares getUOE");
        check(ms.contains("instanceOrNull"), "declares instanceOrNull");
        check(ms.contains("mergeSlotsWithScope"), "declares mergeSlotsWithScope");
        check(ms.contains("populateArray"), "declares populateArray");
        check(ms.contains("populateArrayBootstrap"), "declares populateArrayBootstrap");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("replaceByteCodeValue"), "declares replaceByteCodeValue");
        check(ms.contains("stringify"), "declares stringify");
        check(ms.contains("toDoubleArray"), "declares toDoubleArray");
        check(ms.contains("toLongArray"), "declares toLongArray");
        check(ms.contains("toObjectArray"), "declares toObjectArray");
        check(ms.contains("writeObject"), "declares writeObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ASSERT_ARRAY_LENGTH"), "declares field ASSERT_ARRAY_LENGTH");
        check(fs.contains("BOOTSTRAP"), "declares field BOOTSTRAP");
        check(fs.contains("GET_BYTECODE_SLOTS"), "declares field GET_BYTECODE_SLOTS");
        check(fs.contains("GET_PROGRAM_POINT"), "declares field GET_PROGRAM_POINT");
        check(fs.contains("GET_RETURN_VALUE"), "declares field GET_RETURN_VALUE");
        check(fs.contains("INSTANCE_OR_NULL"), "declares field INSTANCE_OR_NULL");
        check(fs.contains("MH"), "declares field MH");
        check(fs.contains("POPULATE_ARRAY"), "declares field POPULATE_ARRAY");
        check(fs.contains("TO_DOUBLE_ARRAY"), "declares field TO_DOUBLE_ARRAY");
        check(fs.contains("TO_LONG_ARRAY"), "declares field TO_LONG_ARRAY");
        check(fs.contains("TO_OBJECT_ARRAY"), "declares field TO_OBJECT_ARRAY");
        check(fs.contains("byteCodeSlots"), "declares field byteCodeSlots");
        check(fs.contains("previousContinuationEntryPoints"), "declares field previousContinuationEntryPoints");
        check(fs.contains("runtimeScope"), "declares field runtimeScope");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.UnwarrantedOptimismException", "[Ljava.lang.Object;", "[Ljava.lang.String;", "[I"), "declares ctor(jdk.nashorn.internal.runtime.UnwarrantedOptimismException,[Ljava.lang.Object;,[Ljava.lang.String;,[I)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
