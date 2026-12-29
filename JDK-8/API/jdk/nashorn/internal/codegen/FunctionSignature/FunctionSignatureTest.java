/*
 * @test
 * @summary jdk.nashorn.internal.codegen.FunctionSignature conformance: hierarchy and declared members via reflection.
 * @run main FunctionSignatureTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FunctionSignatureTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.FunctionSignature");
        check(c.getName().equals("jdk.nashorn.internal.codegen.FunctionSignature"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getMethodType"), "declares getMethodType");
        check(ms.contains("getParamTypes"), "declares getParamTypes");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("objectArgs"), "declares objectArgs");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeArray"), "declares typeArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("descriptor"), "declares field descriptor");
        check(fs.contains("methodType"), "declares field methodType");
        check(fs.contains("paramTypes"), "declares field paramTypes");
        check(fs.contains("returnType"), "declares field returnType");
        check(hasCtor(c, "boolean", "boolean", "jdk.nashorn.internal.codegen.types.Type", "[Ljdk.nashorn.internal.codegen.types.Type;"), "declares ctor(boolean,boolean,jdk.nashorn.internal.codegen.types.Type,[Ljdk.nashorn.internal.codegen.types.Type;)");
        check(hasCtor(c, "boolean", "boolean", "jdk.nashorn.internal.codegen.types.Type", "int"), "declares ctor(boolean,boolean,jdk.nashorn.internal.codegen.types.Type,int)");
        check(hasCtor(c, "boolean", "boolean", "jdk.nashorn.internal.codegen.types.Type", "java.util.List"), "declares ctor(boolean,boolean,jdk.nashorn.internal.codegen.types.Type,java.util.List)");
        check(hasCtor(c, "jdk.nashorn.internal.ir.FunctionNode"), "declares ctor(jdk.nashorn.internal.ir.FunctionNode)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
