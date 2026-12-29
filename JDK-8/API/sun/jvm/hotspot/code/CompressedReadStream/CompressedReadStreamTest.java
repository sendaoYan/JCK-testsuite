/*
 * @test
 * @summary sun.jvm.hotspot.code.CompressedReadStream conformance: hierarchy and declared members via reflection.
 * @run main CompressedReadStreamTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CompressedReadStreamTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.CompressedReadStream");
        check(c.getName().equals("sun.jvm.hotspot.code.CompressedReadStream"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.code.CompressedStream"), "superclass sun.jvm.hotspot.code.CompressedStream");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("read"), "declares read");
        check(ms.contains("readBoolean"), "declares readBoolean");
        check(ms.contains("readByte"), "declares readByte");
        check(ms.contains("readChar"), "declares readChar");
        check(ms.contains("readDouble"), "declares readDouble");
        check(ms.contains("readFloat"), "declares readFloat");
        check(ms.contains("readInt"), "declares readInt");
        check(ms.contains("readIntMb"), "declares readIntMb");
        check(ms.contains("readLong"), "declares readLong");
        check(ms.contains("readShort"), "declares readShort");
        check(ms.contains("readSignedInt"), "declares readSignedInt");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "int"), "declares ctor(sun.jvm.hotspot.debugger.Address,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
