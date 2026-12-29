/*
 * @test
 * @summary sun.jvm.hotspot.oops.Oop conformance: hierarchy and declared members via reflection.
 * @run main OopTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OopTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Oop");
        check(c.getName().equals("sun.jvm.hotspot.oops.Oop"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("alignObjectOffset"), "declares alignObjectOffset");
        check(ms.contains("alignObjectSize"), "declares alignObjectSize");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getHandle"), "declares getHandle");
        check(ms.contains("getHeaderSize"), "declares getHeaderSize");
        check(ms.contains("getHeap"), "declares getHeap");
        check(ms.contains("getKlass"), "declares getKlass");
        check(ms.contains("getKlassForOopHandle"), "declares getKlassForOopHandle");
        check(ms.contains("getMark"), "declares getMark");
        check(ms.contains("getObjectSize"), "declares getObjectSize");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("identityHash"), "declares identityHash");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isA"), "declares isA");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isInstance"), "declares isInstance");
        check(ms.contains("isInstanceRef"), "declares isInstanceRef");
        check(ms.contains("isObjArray"), "declares isObjArray");
        check(ms.contains("isThread"), "declares isThread");
        check(ms.contains("isTypeArray"), "declares isTypeArray");
        check(ms.contains("iterate"), "declares iterate");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("printOopAddressOn"), "declares printOopAddressOn");
        check(ms.contains("printOopValueOn"), "declares printOopValueOn");
        check(ms.contains("printRaw"), "declares printRaw");
        check(ms.contains("printRawOn"), "declares printRawOn");
        check(ms.contains("printValue"), "declares printValue");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("slowIdentityHash"), "declares slowIdentityHash");
        check(ms.contains("verify"), "declares verify");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("compressedKlass"), "declares field compressedKlass");
        check(fs.contains("handle"), "declares field handle");
        check(fs.contains("headerSize"), "declares field headerSize");
        check(fs.contains("heap"), "declares field heap");
        check(fs.contains("klass"), "declares field klass");
        check(fs.contains("mark"), "declares field mark");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.OopHandle", "sun.jvm.hotspot.oops.ObjectHeap"), "declares ctor(sun.jvm.hotspot.debugger.OopHandle,sun.jvm.hotspot.oops.ObjectHeap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
