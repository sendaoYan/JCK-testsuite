/*
 * @test
 * @summary com.sun.tools.javac.code.TypeTag conformance: hierarchy and declared members via reflection.
 * @run main TypeTagTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTagTest {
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
        Class<?> c = load("com.sun.tools.javac.code.TypeTag");
        check(c.getName().equals("com.sun.tools.javac.code.TypeTag"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getKindLiteral"), "declares getKindLiteral");
        check(ms.contains("getPrimitiveTypeKind"), "declares getPrimitiveTypeKind");
        check(ms.contains("getTypeTagCount"), "declares getTypeTagCount");
        check(ms.contains("isStrictSubRangeOf"), "declares isStrictSubRangeOf");
        check(ms.contains("isSubRangeOf"), "declares isSubRangeOf");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ARRAY"), "declares field ARRAY");
        check(fs.contains("BOOLEAN"), "declares field BOOLEAN");
        check(fs.contains("BOT"), "declares field BOT");
        check(fs.contains("BYTE"), "declares field BYTE");
        check(fs.contains("CHAR"), "declares field CHAR");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("DEFERRED"), "declares field DEFERRED");
        check(fs.contains("DOUBLE"), "declares field DOUBLE");
        check(fs.contains("ERROR"), "declares field ERROR");
        check(fs.contains("FLOAT"), "declares field FLOAT");
        check(fs.contains("FORALL"), "declares field FORALL");
        check(fs.contains("INT"), "declares field INT");
        check(fs.contains("LONG"), "declares field LONG");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("NONE"), "declares field NONE");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("SHORT"), "declares field SHORT");
        check(fs.contains("TYPEVAR"), "declares field TYPEVAR");
        check(fs.contains("UNDETVAR"), "declares field UNDETVAR");
        check(fs.contains("UNINITIALIZED_OBJECT"), "declares field UNINITIALIZED_OBJECT");
        check(fs.contains("UNINITIALIZED_THIS"), "declares field UNINITIALIZED_THIS");
        check(fs.contains("UNKNOWN"), "declares field UNKNOWN");
        check(fs.contains("VOID"), "declares field VOID");
        check(fs.contains("WILDCARD"), "declares field WILDCARD");
        check(fs.contains("isPrimitive"), "declares field isPrimitive");
        check(fs.contains("numericClass"), "declares field numericClass");
        check(fs.contains("superClasses"), "declares field superClasses");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "int", "int", "boolean"), "declares ctor(java.lang.String,int,int,int,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
