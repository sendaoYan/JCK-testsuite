/*
 * @test
 * @summary jdk.nashorn.internal.runtime.UnwarrantedOptimismException conformance: hierarchy and declared members via reflection.
 * @run main UnwarrantedOptimismExceptionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UnwarrantedOptimismExceptionTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.UnwarrantedOptimismException");
        check(c.getName().equals("jdk.nashorn.internal.runtime.UnwarrantedOptimismException"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.RuntimeException"), "superclass java.lang.RuntimeException");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createNarrowest"), "declares createNarrowest");
        check(ms.contains("getMessage"), "declares getMessage");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getReturnValueDestructive"), "declares getReturnValueDestructive");
        check(ms.contains("getReturnValueNonDestructive"), "declares getReturnValueNonDestructive");
        check(ms.contains("hasInvalidProgramPoint"), "declares hasInvalidProgramPoint");
        check(ms.contains("hasPrimitiveReturnValue"), "declares hasPrimitiveReturnValue");
        check(ms.contains("isValid"), "declares isValid");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("writeObject"), "declares writeObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIRST_PROGRAM_POINT"), "declares field FIRST_PROGRAM_POINT");
        check(fs.contains("INVALID_PROGRAM_POINT"), "declares field INVALID_PROGRAM_POINT");
        check(fs.contains("programPoint"), "declares field programPoint");
        check(fs.contains("returnType"), "declares field returnType");
        check(fs.contains("returnValue"), "declares field returnValue");
        check(hasCtor(c, "java.lang.Object", "int"), "declares ctor(java.lang.Object,int)");
        check(hasCtor(c, "java.lang.Object", "int", "jdk.nashorn.internal.codegen.types.Type"), "declares ctor(java.lang.Object,int,jdk.nashorn.internal.codegen.types.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
