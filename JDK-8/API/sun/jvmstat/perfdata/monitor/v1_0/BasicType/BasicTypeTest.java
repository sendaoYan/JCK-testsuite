/*
 * @test
 * @summary sun.jvmstat.perfdata.monitor.v1_0.BasicType conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.jvmstat.perfdata.monitor.v1_0.BasicType");
        check(c.getName().equals("sun.jvmstat.perfdata.monitor.v1_0.BasicType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("intValue"), "declares intValue");
        check(ms.contains("toBasicType"), "declares toBasicType");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ADDRESS"), "declares field ADDRESS");
        check(fs.contains("ARRAY"), "declares field ARRAY");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("ILLEGAL"), "declares field ILLEGAL");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("OBJECT"), "declares field OBJECT");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("basicTypes"), "declares field basicTypes");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
