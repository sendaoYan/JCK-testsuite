/*
 * @test
 * @summary sun.jvm.hotspot.types.basic.BasicType conformance: hierarchy and declared members via reflection.
 * @run main BasicTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.types.basic.BasicType");
        check(c.getName().equals("sun.jvm.hotspot.types.basic.BasicType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.types.Type"), "implements sun.jvm.hotspot.types.Type");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addField"), "declares addField");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAddressField"), "declares getAddressField");
        check(ms.contains("getCIntegerField"), "declares getCIntegerField");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getFields"), "declares getFields");
        check(ms.contains("getJBooleanField"), "declares getJBooleanField");
        check(ms.contains("getJByteField"), "declares getJByteField");
        check(ms.contains("getJCharField"), "declares getJCharField");
        check(ms.contains("getJDoubleField"), "declares getJDoubleField");
        check(ms.contains("getJFloatField"), "declares getJFloatField");
        check(ms.contains("getJIntField"), "declares getJIntField");
        check(ms.contains("getJLongField"), "declares getJLongField");
        check(ms.contains("getJShortField"), "declares getJShortField");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNarrowOopField"), "declares getNarrowOopField");
        check(ms.contains("getOopField"), "declares getOopField");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSuperclass"), "declares getSuperclass");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isCIntegerType"), "declares isCIntegerType");
        check(ms.contains("isCStringType"), "declares isCStringType");
        check(ms.contains("isJavaPrimitiveType"), "declares isJavaPrimitiveType");
        check(ms.contains("isOopType"), "declares isOopType");
        check(ms.contains("isPointerType"), "declares isPointerType");
        check(ms.contains("removeField"), "declares removeField");
        check(ms.contains("setIsJavaPrimitiveType"), "declares setIsJavaPrimitiveType");
        check(ms.contains("setIsOopType"), "declares setIsOopType");
        check(ms.contains("setSize"), "declares setSize");
        check(ms.contains("setSuperclass"), "declares setSuperclass");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("db"), "declares field db");
        check(fs.contains("fieldList"), "declares field fieldList");
        check(fs.contains("isJavaPrimitiveType"), "declares field isJavaPrimitiveType");
        check(fs.contains("isOopType"), "declares field isOopType");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("nameToFieldMap"), "declares field nameToFieldMap");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("superclass"), "declares field superclass");
        check(hasCtor(c, "sun.jvm.hotspot.types.basic.BasicTypeDataBase", "java.lang.String"), "declares ctor(sun.jvm.hotspot.types.basic.BasicTypeDataBase,java.lang.String)");
        check(hasCtor(c, "sun.jvm.hotspot.types.basic.BasicTypeDataBase", "java.lang.String", "sun.jvm.hotspot.types.Type"), "declares ctor(sun.jvm.hotspot.types.basic.BasicTypeDataBase,java.lang.String,sun.jvm.hotspot.types.Type)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
