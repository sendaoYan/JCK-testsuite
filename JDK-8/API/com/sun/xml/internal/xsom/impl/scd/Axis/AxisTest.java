/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.scd.Axis conformance: hierarchy and declared members via reflection.
 * @run main AxisTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AxisTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.scd.Axis");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.scd.Axis"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("isModelGroup"), "declares isModelGroup");
        check(ms.contains("iterator"), "declares iterator");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRIBUTE"), "declares field ATTRIBUTE");
        check(fs.contains("ATTRIBUTE_GROUP"), "declares field ATTRIBUTE_GROUP");
        check(fs.contains("ATTRIBUTE_WILDCARD"), "declares field ATTRIBUTE_WILDCARD");
        check(fs.contains("BASETYPE"), "declares field BASETYPE");
        check(fs.contains("DESCENDANTS"), "declares field DESCENDANTS");
        check(fs.contains("ELEMENT"), "declares field ELEMENT");
        check(fs.contains("FACET"), "declares field FACET");
        check(fs.contains("IDENTITY_CONSTRAINT"), "declares field IDENTITY_CONSTRAINT");
        check(fs.contains("INTERMEDIATE_SKIP"), "declares field INTERMEDIATE_SKIP");
        check(fs.contains("ITEM_TYPE"), "declares field ITEM_TYPE");
        check(fs.contains("MEMBER_TYPE"), "declares field MEMBER_TYPE");
        check(fs.contains("MODELGROUP_ALL"), "declares field MODELGROUP_ALL");
        check(fs.contains("MODELGROUP_ANY"), "declares field MODELGROUP_ANY");
        check(fs.contains("MODELGROUP_CHOICE"), "declares field MODELGROUP_CHOICE");
        check(fs.contains("MODELGROUP_SEQUENCE"), "declares field MODELGROUP_SEQUENCE");
        check(fs.contains("MODEL_GROUP_DECL"), "declares field MODEL_GROUP_DECL");
        check(fs.contains("NOTATION"), "declares field NOTATION");
        check(fs.contains("PRIMITIVE_TYPE"), "declares field PRIMITIVE_TYPE");
        check(fs.contains("REFERENCED_KEY"), "declares field REFERENCED_KEY");
        check(fs.contains("ROOT"), "declares field ROOT");
        check(fs.contains("SCOPE"), "declares field SCOPE");
        check(fs.contains("SUBSTITUTION_GROUP"), "declares field SUBSTITUTION_GROUP");
        check(fs.contains("TYPE_DEFINITION"), "declares field TYPE_DEFINITION");
        check(fs.contains("WILDCARD"), "declares field WILDCARD");
        check(fs.contains("X_SCHEMA"), "declares field X_SCHEMA");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
