/*
 * @test
 * @summary sun.jvm.hotspot.utilities.HeapGXLWriter conformance: hierarchy and declared members via reflection.
 * @run main HeapGXLWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HeapGXLWriterTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.HeapGXLWriter");
        check(c.getName().equals("sun.jvm.hotspot.utilities.HeapGXLWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.utilities.AbstractHeapGraphWriter"), "superclass sun.jvm.hotspot.utilities.AbstractHeapGraphWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("escapeXMLChars"), "declares escapeXMLChars");
        check(ms.contains("getID"), "declares getID");
        check(ms.contains("identifierToXMLName"), "declares identifierToXMLName");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeArrayLength"), "declares writeArrayLength");
        check(ms.contains("writeAttribute"), "declares writeAttribute");
        check(ms.contains("writeBooleanField"), "declares writeBooleanField");
        check(ms.contains("writeByteField"), "declares writeByteField");
        check(ms.contains("writeCharField"), "declares writeCharField");
        check(ms.contains("writeClass"), "declares writeClass");
        check(ms.contains("writeDoubleField"), "declares writeDoubleField");
        check(ms.contains("writeEdge"), "declares writeEdge");
        check(ms.contains("writeField"), "declares writeField");
        check(ms.contains("writeFloatField"), "declares writeFloatField");
        check(ms.contains("writeHeapFooter"), "declares writeHeapFooter");
        check(ms.contains("writeHeapHeader"), "declares writeHeapHeader");
        check(ms.contains("writeIntField"), "declares writeIntField");
        check(ms.contains("writeLongField"), "declares writeLongField");
        check(ms.contains("writeObjectArray"), "declares writeObjectArray");
        check(ms.contains("writeObjectFooter"), "declares writeObjectFooter");
        check(ms.contains("writeObjectHeader"), "declares writeObjectHeader");
        check(ms.contains("writePrimitiveArray"), "declares writePrimitiveArray");
        check(ms.contains("writeReferenceField"), "declares writeReferenceField");
        check(ms.contains("writeShortField"), "declares writeShortField");
        check(ms.contains("writeVMInfo"), "declares writeVMInfo");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ENCODING"), "declares field ENCODING");
        check(fs.contains("isArray"), "declares field isArray");
        check(fs.contains("out"), "declares field out");
        check(fs.contains("refFields"), "declares field refFields");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
