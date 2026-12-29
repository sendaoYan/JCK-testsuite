/*
 * @test
 * @summary sun.jvm.hotspot.runtime.BasicType conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.jvm.hotspot.runtime.BasicType");
        check(c.getName().equals("sun.jvm.hotspot.runtime.BasicType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("charToBasicType"), "declares charToBasicType");
        check(ms.contains("charToType"), "declares charToType");
        check(ms.contains("getTAddress"), "declares getTAddress");
        check(ms.contains("getTArray"), "declares getTArray");
        check(ms.contains("getTBoolean"), "declares getTBoolean");
        check(ms.contains("getTByte"), "declares getTByte");
        check(ms.contains("getTChar"), "declares getTChar");
        check(ms.contains("getTConflict"), "declares getTConflict");
        check(ms.contains("getTDouble"), "declares getTDouble");
        check(ms.contains("getTFloat"), "declares getTFloat");
        check(ms.contains("getTIllegal"), "declares getTIllegal");
        check(ms.contains("getTInt"), "declares getTInt");
        check(ms.contains("getTLong"), "declares getTLong");
        check(ms.contains("getTObject"), "declares getTObject");
        check(ms.contains("getTShort"), "declares getTShort");
        check(ms.contains("getTVoid"), "declares getTVoid");
        check(ms.contains("getType"), "declares getType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("T_ADDRESS"), "declares field T_ADDRESS");
        check(fs.contains("T_ARRAY"), "declares field T_ARRAY");
        check(fs.contains("T_BOOLEAN"), "declares field T_BOOLEAN");
        check(fs.contains("T_BYTE"), "declares field T_BYTE");
        check(fs.contains("T_CHAR"), "declares field T_CHAR");
        check(fs.contains("T_CONFLICT"), "declares field T_CONFLICT");
        check(fs.contains("T_DOUBLE"), "declares field T_DOUBLE");
        check(fs.contains("T_FLOAT"), "declares field T_FLOAT");
        check(fs.contains("T_ILLEGAL"), "declares field T_ILLEGAL");
        check(fs.contains("T_INT"), "declares field T_INT");
        check(fs.contains("T_LONG"), "declares field T_LONG");
        check(fs.contains("T_OBJECT"), "declares field T_OBJECT");
        check(fs.contains("T_SHORT"), "declares field T_SHORT");
        check(fs.contains("T_VOID"), "declares field T_VOID");
        check(fs.contains("tAddress"), "declares field tAddress");
        check(fs.contains("tArray"), "declares field tArray");
        check(fs.contains("tBoolean"), "declares field tBoolean");
        check(fs.contains("tByte"), "declares field tByte");
        check(fs.contains("tChar"), "declares field tChar");
        check(fs.contains("tConflict"), "declares field tConflict");
        check(fs.contains("tDouble"), "declares field tDouble");
        check(fs.contains("tFloat"), "declares field tFloat");
        check(fs.contains("tIllegal"), "declares field tIllegal");
        check(fs.contains("tInt"), "declares field tInt");
        check(fs.contains("tLong"), "declares field tLong");
        check(fs.contains("tObject"), "declares field tObject");
        check(fs.contains("tShort"), "declares field tShort");
        check(fs.contains("tVoid"), "declares field tVoid");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "int"), "declares ctor(int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
