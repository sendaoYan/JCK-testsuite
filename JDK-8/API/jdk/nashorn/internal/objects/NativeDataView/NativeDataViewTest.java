/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeDataView conformance: hierarchy and declared members via reflection.
 * @run main NativeDataViewTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeDataViewTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeDataView");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeDataView"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("G$buffer"), "declares G$buffer");
        check(ms.contains("G$byteLength"), "declares G$byteLength");
        check(ms.contains("G$byteOffset"), "declares G$byteOffset");
        check(ms.contains("bufferFrom"), "declares bufferFrom");
        check(ms.contains("checkSelf"), "declares checkSelf");
        check(ms.contains("constructor"), "declares constructor");
        check(ms.contains("getBuffer"), "declares getBuffer");
        check(ms.contains("getFloat32"), "declares getFloat32");
        check(ms.contains("getFloat64"), "declares getFloat64");
        check(ms.contains("getInt16"), "declares getInt16");
        check(ms.contains("getInt32"), "declares getInt32");
        check(ms.contains("getInt8"), "declares getInt8");
        check(ms.contains("getUint16"), "declares getUint16");
        check(ms.contains("getUint32"), "declares getUint32");
        check(ms.contains("getUint8"), "declares getUint8");
        check(ms.contains("setFloat32"), "declares setFloat32");
        check(ms.contains("setFloat64"), "declares setFloat64");
        check(ms.contains("setInt16"), "declares setInt16");
        check(ms.contains("setInt32"), "declares setInt32");
        check(ms.contains("setInt8"), "declares setInt8");
        check(ms.contains("setUint16"), "declares setUint16");
        check(ms.contains("setUint32"), "declares setUint32");
        check(ms.contains("setUint8"), "declares setUint8");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("byteLength"), "declares field byteLength");
        check(fs.contains("byteOffset"), "declares field byteOffset");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer", "int"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer,int)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer", "int", "int"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer,int,int)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer", "java.nio.ByteBuffer", "int"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer,java.nio.ByteBuffer,int)");
        check(hasCtor(c, "jdk.nashorn.internal.objects.NativeArrayBuffer", "java.nio.ByteBuffer", "int", "int"), "declares ctor(jdk.nashorn.internal.objects.NativeArrayBuffer,java.nio.ByteBuffer,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
