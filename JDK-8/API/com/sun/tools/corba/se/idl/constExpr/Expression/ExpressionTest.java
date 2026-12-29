/*
 * @test
 * @summary com.sun.tools.corba.se.idl.constExpr.Expression conformance: hierarchy and declared members via reflection.
 * @run main ExpressionTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ExpressionTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.constExpr.Expression");
        check(c.getName().equals("com.sun.tools.corba.se.idl.constExpr.Expression"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("coerceToTarget"), "declares coerceToTarget");
        check(ms.contains("defaultType"), "declares defaultType");
        check(ms.contains("evaluate"), "declares evaluate");
        check(ms.contains("rep"), "declares rep");
        check(ms.contains("toSignedTarget"), "declares toSignedTarget");
        check(ms.contains("toUnsigned"), "declares toUnsigned");
        check(ms.contains("toUnsignedTarget"), "declares toUnsignedTarget");
        check(ms.contains("type"), "declares type");
        check(ms.contains("value"), "declares value");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_rep"), "declares field _rep");
        check(fs.contains("_type"), "declares field _type");
        check(fs.contains("_value"), "declares field _value");
        check(fs.contains("lMax"), "declares field lMax");
        check(fs.contains("lMin"), "declares field lMin");
        check(fs.contains("llMax"), "declares field llMax");
        check(fs.contains("llMin"), "declares field llMin");
        check(fs.contains("negOne"), "declares field negOne");
        check(fs.contains("one"), "declares field one");
        check(fs.contains("sMax"), "declares field sMax");
        check(fs.contains("sMin"), "declares field sMin");
        check(fs.contains("two"), "declares field two");
        check(fs.contains("twoPow15"), "declares field twoPow15");
        check(fs.contains("twoPow16"), "declares field twoPow16");
        check(fs.contains("twoPow31"), "declares field twoPow31");
        check(fs.contains("twoPow32"), "declares field twoPow32");
        check(fs.contains("twoPow63"), "declares field twoPow63");
        check(fs.contains("twoPow64"), "declares field twoPow64");
        check(fs.contains("ulMax"), "declares field ulMax");
        check(fs.contains("ulMin"), "declares field ulMin");
        check(fs.contains("ullMax"), "declares field ullMax");
        check(fs.contains("ullMin"), "declares field ullMin");
        check(fs.contains("usMax"), "declares field usMax");
        check(fs.contains("usMin"), "declares field usMin");
        check(fs.contains("zero"), "declares field zero");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
