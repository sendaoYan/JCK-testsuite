/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeArrayBuffer conformance: hierarchy and declared members via reflection.
 * @run main NativeArrayBufferTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeArrayBufferTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeArrayBuffer");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeArrayBuffer"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("adjustIndex"), "declares adjustIndex");
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("clamp"), "declares clamp");
        check(ms.contains("cloneBuffer"), "declares cloneBuffer");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("getBuffer"), "declares getBuffer");
        check(ms.contains("getByteLength"), "declares getByteLength");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getNioBuffer"), "declares getNioBuffer");
        check(ms.contains("isView"), "declares isView");
        check(ms.contains("slice"), "declares slice");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("nb"), "declares field nb");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "java.nio.ByteBuffer"), "declares ctor(java.nio.ByteBuffer)");
        check(hasCtor(c, "java.nio.ByteBuffer", "jdk.nashorn.internal.objects.Global"), "declares ctor(java.nio.ByteBuffer,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer", "int", "int"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
