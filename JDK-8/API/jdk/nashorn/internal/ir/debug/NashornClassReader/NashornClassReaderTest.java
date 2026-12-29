/*
 * @test
 * @summary jdk.nashorn.internal.ir.debug.NashornClassReader conformance: hierarchy and declared members via reflection.
 * @run main NashornClassReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NashornClassReaderTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.debug.NashornClassReader");
        check(c.getName().equals("jdk.nashorn.internal.ir.debug.NashornClassReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.internal.org.objectweb.asm.ClassReader"), "superclass jdk.internal.org.objectweb.asm.ClassReader");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("fullyQualifiedName"), "declares fullyQualifiedName");
        check(ms.contains("getExtraLabels"), "declares getExtraLabels");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseCode"), "declares parseCode");
        check(ms.contains("readByte"), "declares readByte");
        check(ms.contains("readInt"), "declares readInt");
        check(ms.contains("readLabel"), "declares readLabel");
        check(ms.contains("readLong"), "declares readLong");
        check(ms.contains("readShort"), "declares readShort");
        check(ms.contains("readUTF"), "declares readUTF");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("labelMap"), "declares field labelMap");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "[B"), "declares ctor([B)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
