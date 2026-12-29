/*
 * @test
 * @summary com.sun.tools.classfile.StackMapTable_attribute.verification_type_info conformance: hierarchy and declared members via reflection.
 * @run main verification_type_infoTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class verification_type_infoTest {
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
        Class<?> c = load("com.sun.tools.classfile.StackMapTable_attribute$verification_type_info");
        check(c.getName().equals("com.sun.tools.classfile.StackMapTable_attribute$verification_type_info"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("length"), "declares length");
        check(ms.contains("read"), "declares read");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ITEM_Double"), "declares field ITEM_Double");
        check(fs.contains("ITEM_Float"), "declares field ITEM_Float");
        check(fs.contains("ITEM_Integer"), "declares field ITEM_Integer");
        check(fs.contains("ITEM_Long"), "declares field ITEM_Long");
        check(fs.contains("ITEM_Null"), "declares field ITEM_Null");
        check(fs.contains("ITEM_Object"), "declares field ITEM_Object");
        check(fs.contains("ITEM_Top"), "declares field ITEM_Top");
        check(fs.contains("ITEM_Uninitialized"), "declares field ITEM_Uninitialized");
        check(fs.contains("ITEM_UninitializedThis"), "declares field ITEM_UninitializedThis");
        check(fs.contains("tag"), "declares field tag");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
