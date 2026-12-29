/*
 * @test
 * @summary jdk.nashorn.internal.codegen.ObjectCreator conformance: hierarchy and declared members via reflection.
 * @run main ObjectCreatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectCreatorTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.ObjectCreator");
        check(c.getName().equals("jdk.nashorn.internal.codegen.ObjectCreator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.codegen.CodeGenerator$SplitLiteralCreator"), "implements jdk.nashorn.internal.codegen.CodeGenerator$SplitLiteralCreator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createObject"), "declares createObject");
        check(ms.contains("getAllocatorClass"), "declares getAllocatorClass");
        check(ms.contains("getMap"), "declares getMap");
        check(ms.contains("hasArguments"), "declares hasArguments");
        check(ms.contains("isScope"), "declares isScope");
        check(ms.contains("loadIndex"), "declares loadIndex");
        check(ms.contains("loadMap"), "declares loadMap");
        check(ms.contains("loadScope"), "declares loadScope");
        check(ms.contains("loadTuple"), "declares loadTuple");
        check(ms.contains("loadValue"), "declares loadValue");
        check(ms.contains("makeMap"), "declares makeMap");
        check(ms.contains("makeObject"), "declares makeObject");
        check(ms.contains("newMapCreator"), "declares newMapCreator");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("codegen"), "declares field codegen");
        check(fs.contains("hasArguments"), "declares field hasArguments");
        check(fs.contains("isScope"), "declares field isScope");
        check(fs.contains("propertyMap"), "declares field propertyMap");
        check(fs.contains("tuples"), "declares field tuples");
        check(hasCtor(c, "jdk.nashorn.internal.codegen.CodeGenerator", "java.util.List", "boolean", "boolean"), "declares ctor(jdk.nashorn.internal.codegen.CodeGenerator,java.util.List,boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
