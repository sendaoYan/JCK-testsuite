/*
 * @test
 * @summary jdk.internal.dynalink.linker.GuardedInvocation conformance: hierarchy and declared members via reflection.
 * @run main GuardedInvocationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class GuardedInvocationTest {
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
        Class<?> c = load("jdk.internal.dynalink.linker.GuardedInvocation");
        check(c.getName().equals("jdk.internal.dynalink.linker.GuardedInvocation"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addSwitchPoint"), "declares addSwitchPoint");
        check(ms.contains("asType"), "declares asType");
        check(ms.contains("asTypeSafeReturn"), "declares asTypeSafeReturn");
        check(ms.contains("assertType"), "declares assertType");
        check(ms.contains("compose"), "declares compose");
        check(ms.contains("dropArguments"), "declares dropArguments");
        check(ms.contains("filterArguments"), "declares filterArguments");
        check(ms.contains("getException"), "declares getException");
        check(ms.contains("getGuard"), "declares getGuard");
        check(ms.contains("getInvocation"), "declares getInvocation");
        check(ms.contains("getSwitchPoints"), "declares getSwitchPoints");
        check(ms.contains("hasBeenInvalidated"), "declares hasBeenInvalidated");
        check(ms.contains("replaceMethods"), "declares replaceMethods");
        check(ms.contains("replaceMethodsOrThis"), "declares replaceMethodsOrThis");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("exception"), "declares field exception");
        check(fs.contains("guard"), "declares field guard");
        check(fs.contains("invocation"), "declares field invocation");
        check(fs.contains("switchPoints"), "declares field switchPoints");
        check(hasCtor(c, "java.lang.invoke.MethodHandle"), "declares ctor(java.lang.invoke.MethodHandle)");
        check(hasCtor(c, "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle"), "declares ctor(java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle)");
        check(hasCtor(c, "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle", "[Ljava.lang.invoke.SwitchPoint;", "java.lang.Class"), "declares ctor(java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle,[Ljava.lang.invoke.SwitchPoint;,java.lang.Class)");
        check(hasCtor(c, "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle", "java.lang.invoke.SwitchPoint"), "declares ctor(java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle,java.lang.invoke.SwitchPoint)");
        check(hasCtor(c, "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle", "java.lang.invoke.SwitchPoint", "java.lang.Class"), "declares ctor(java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle,java.lang.invoke.SwitchPoint,java.lang.Class)");
        check(hasCtor(c, "java.lang.invoke.MethodHandle", "java.lang.invoke.SwitchPoint"), "declares ctor(java.lang.invoke.MethodHandle,java.lang.invoke.SwitchPoint)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
