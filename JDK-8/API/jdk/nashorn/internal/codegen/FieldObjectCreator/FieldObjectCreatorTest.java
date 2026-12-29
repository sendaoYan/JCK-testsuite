/*
 * @test
 * @summary jdk.nashorn.internal.codegen.FieldObjectCreator conformance: hierarchy and declared members via reflection.
 * @run main FieldObjectCreatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FieldObjectCreatorTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.FieldObjectCreator");
        check(c.getName().equals("jdk.nashorn.internal.codegen.FieldObjectCreator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.codegen.ObjectCreator"), "superclass jdk.nashorn.internal.codegen.ObjectCreator");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("countFields"), "declares countFields");
        check(ms.contains("createObject"), "declares createObject");
        check(ms.contains("findClass"), "declares findClass");
        check(ms.contains("getAllocatorClass"), "declares getAllocatorClass");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("makeMap"), "declares makeMap");
        check(ms.contains("populateRange"), "declares populateRange");
        check(ms.contains("putField"), "declares putField");
        check(ms.contains("putSlot"), "declares putSlot");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("callSiteFlags"), "declares field callSiteFlags");
        check(fs.contains("evalCode"), "declares field evalCode");
        check(fs.contains("fieldCount"), "declares field fieldCount");
        check(fs.contains("fieldObjectClass"), "declares field fieldObjectClass");
        check(fs.contains("fieldObjectClassName"), "declares field fieldObjectClassName");
        check(fs.contains("paddedFieldCount"), "declares field paddedFieldCount");
        check(fs.contains("paramCount"), "declares field paramCount");
        check(hasCtor(c, "jdk.nashorn.internal.codegen.CodeGenerator", "java.util.List"), "declares ctor(jdk.nashorn.internal.codegen.CodeGenerator,java.util.List)");
        check(hasCtor(c, "jdk.nashorn.internal.codegen.CodeGenerator", "java.util.List", "boolean", "boolean"), "declares ctor(jdk.nashorn.internal.codegen.CodeGenerator,java.util.List,boolean,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
