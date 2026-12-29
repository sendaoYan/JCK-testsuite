/*
 * @test
 * @summary sun.jvm.hotspot.oops.Field conformance: hierarchy and declared members via reflection.
 * @run main FieldTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FieldTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.Field");
        check(c.getName().equals("sun.jvm.hotspot.oops.Field"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAccessFlags"), "declares getAccessFlags");
        check(ms.contains("getAccessFlagsObj"), "declares getAccessFlagsObj");
        check(ms.contains("getFieldHolder"), "declares getFieldHolder");
        check(ms.contains("getFieldIndex"), "declares getFieldIndex");
        check(ms.contains("getFieldType"), "declares getFieldType");
        check(ms.contains("getGenericSignature"), "declares getGenericSignature");
        check(ms.contains("getID"), "declares getID");
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("hasInitialValue"), "declares hasInitialValue");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("isEnumConstant"), "declares isEnumConstant");
        check(ms.contains("isFinal"), "declares isFinal");
        check(ms.contains("isNamedField"), "declares isNamedField");
        check(ms.contains("isPackagePrivate"), "declares isPackagePrivate");
        check(ms.contains("isPrivate"), "declares isPrivate");
        check(ms.contains("isProtected"), "declares isProtected");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("isStatic"), "declares isStatic");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("isTransient"), "declares isTransient");
        check(ms.contains("isVMField"), "declares isVMField");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("printOn"), "declares printOn");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("accessFlags"), "declares field accessFlags");
        check(fs.contains("fieldIndex"), "declares field fieldIndex");
        check(fs.contains("fieldType"), "declares field fieldType");
        check(fs.contains("genericSignature"), "declares field genericSignature");
        check(fs.contains("holder"), "declares field holder");
        check(fs.contains("id"), "declares field id");
        check(fs.contains("isVMField"), "declares field isVMField");
        check(fs.contains("offset"), "declares field offset");
        check(fs.contains("signature"), "declares field signature");
        check(hasCtor(c, "sun.jvm.hotspot.oops.FieldIdentifier", "long", "boolean"), "declares ctor(sun.jvm.hotspot.oops.FieldIdentifier,long,boolean)");
        check(hasCtor(c, "sun.jvm.hotspot.oops.InstanceKlass", "int"), "declares ctor(sun.jvm.hotspot.oops.InstanceKlass,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
