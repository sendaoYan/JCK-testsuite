/*
 * @test
 * @summary sun.jvm.hotspot.utilities.AbstractHeapGraphWriter conformance: hierarchy and declared members via reflection.
 * @run main AbstractHeapGraphWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AbstractHeapGraphWriterTest {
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
        Class<?> c = load("sun.jvm.hotspot.utilities.AbstractHeapGraphWriter");
        check(c.getName().equals("sun.jvm.hotspot.utilities.AbstractHeapGraphWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.utilities.HeapGraphWriter"), "implements sun.jvm.hotspot.utilities.HeapGraphWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("handleRuntimeException"), "declares handleRuntimeException");
        check(ms.contains("isJavaVisible"), "declares isJavaVisible");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeBooleanField"), "declares writeBooleanField");
        check(ms.contains("writeByteField"), "declares writeByteField");
        check(ms.contains("writeCharField"), "declares writeCharField");
        check(ms.contains("writeClass"), "declares writeClass");
        check(ms.contains("writeDoubleField"), "declares writeDoubleField");
        check(ms.contains("writeFloatField"), "declares writeFloatField");
        check(ms.contains("writeGlobalJNIHandle"), "declares writeGlobalJNIHandle");
        check(ms.contains("writeGlobalJNIHandles"), "declares writeGlobalJNIHandles");
        check(ms.contains("writeHeapFooter"), "declares writeHeapFooter");
        check(ms.contains("writeHeapHeader"), "declares writeHeapHeader");
        check(ms.contains("writeHeapRecordEpilogue"), "declares writeHeapRecordEpilogue");
        check(ms.contains("writeHeapRecordPrologue"), "declares writeHeapRecordPrologue");
        check(ms.contains("writeInstance"), "declares writeInstance");
        check(ms.contains("writeIntField"), "declares writeIntField");
        check(ms.contains("writeInternalObject"), "declares writeInternalObject");
        check(ms.contains("writeJavaThread"), "declares writeJavaThread");
        check(ms.contains("writeJavaThreads"), "declares writeJavaThreads");
        check(ms.contains("writeLongField"), "declares writeLongField");
        check(ms.contains("writeObject"), "declares writeObject");
        check(ms.contains("writeObjectArray"), "declares writeObjectArray");
        check(ms.contains("writeObjectFields"), "declares writeObjectFields");
        check(ms.contains("writeObjectFooter"), "declares writeObjectFooter");
        check(ms.contains("writeObjectHeader"), "declares writeObjectHeader");
        check(ms.contains("writePrimitiveArray"), "declares writePrimitiveArray");
        check(ms.contains("writeReferenceField"), "declares writeReferenceField");
        check(ms.contains("writeShortField"), "declares writeShortField");
        check(ms.contains("writeString"), "declares writeString");
        check(ms.contains("writeThread"), "declares writeThread");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("javaLangClass"), "declares field javaLangClass");
        check(fs.contains("javaLangString"), "declares field javaLangString");
        check(fs.contains("javaLangThread"), "declares field javaLangThread");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
