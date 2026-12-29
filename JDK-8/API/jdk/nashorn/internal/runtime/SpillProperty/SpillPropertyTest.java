/*
 * @test
 * @summary jdk.nashorn.internal.runtime.SpillProperty conformance: hierarchy and declared members via reflection.
 * @run main SpillPropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SpillPropertyTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.SpillProperty");
        check(c.getName().equals("jdk.nashorn.internal.runtime.SpillProperty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.AccessorProperty"), "superclass jdk.nashorn.internal.runtime.AccessorProperty");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("initMethodHandles"), "declares initMethodHandles");
        check(ms.contains("isSpill"), "declares isSpill");
        check(ms.contains("objectGetter"), "declares objectGetter");
        check(ms.contains("objectSetter"), "declares objectSetter");
        check(ms.contains("primitiveGetter"), "declares primitiveGetter");
        check(ms.contains("primitiveSetter"), "declares primitiveSetter");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("OARRAY_GETTER"), "declares field OARRAY_GETTER");
        check(fs.contains("OBJECT_GETTER"), "declares field OBJECT_GETTER");
        check(fs.contains("OBJECT_SETTER"), "declares field OBJECT_SETTER");
        check(fs.contains("PARRAY_GETTER"), "declares field PARRAY_GETTER");
        check(fs.contains("PRIMITIVE_GETTER"), "declares field PRIMITIVE_GETTER");
        check(fs.contains("PRIMITIVE_SETTER"), "declares field PRIMITIVE_SETTER");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        check(hasCtor(c, "java.lang.String", "int", "int", "java.lang.Class"), "declares ctor(java.lang.String,int,int,java.lang.Class)");
        check(hasCtor(c, "java.lang.String", "int", "int", "jdk.nashorn.internal.runtime.ScriptObject", "java.lang.Object"), "declares ctor(java.lang.String,int,int,jdk.nashorn.internal.runtime.ScriptObject,java.lang.Object)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.SpillProperty"), "declares ctor(jdk.nashorn.internal.runtime.SpillProperty)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.SpillProperty", "java.lang.Class"), "declares ctor(jdk.nashorn.internal.runtime.SpillProperty,java.lang.Class)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
