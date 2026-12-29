/*
 * @test
 * @summary com.sun.tools.classfile.CharacterRangeTable_attribute conformance: hierarchy and declared members via reflection.
 * @run main CharacterRangeTable_attributeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CharacterRangeTable_attributeTest {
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
        Class<?> c = load("com.sun.tools.classfile.CharacterRangeTable_attribute");
        check(c.getName().equals("com.sun.tools.classfile.CharacterRangeTable_attribute"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.classfile.Attribute"), "superclass com.sun.tools.classfile.Attribute");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CRT_ASSIGNMENT"), "declares field CRT_ASSIGNMENT");
        check(fs.contains("CRT_BLOCK"), "declares field CRT_BLOCK");
        check(fs.contains("CRT_BRANCH_FALSE"), "declares field CRT_BRANCH_FALSE");
        check(fs.contains("CRT_BRANCH_TRUE"), "declares field CRT_BRANCH_TRUE");
        check(fs.contains("CRT_CREATE"), "declares field CRT_CREATE");
        check(fs.contains("CRT_FLOW_CONTROLLER"), "declares field CRT_FLOW_CONTROLLER");
        check(fs.contains("CRT_FLOW_TARGET"), "declares field CRT_FLOW_TARGET");
        check(fs.contains("CRT_INVOKE"), "declares field CRT_INVOKE");
        check(fs.contains("CRT_STATEMENT"), "declares field CRT_STATEMENT");
        check(fs.contains("character_range_table"), "declares field character_range_table");
        check(hasCtor(c, "com.sun.tools.classfile.ClassReader", "int", "int"), "declares ctor(com.sun.tools.classfile.ClassReader,int,int)");
        check(hasCtor(c, "com.sun.tools.classfile.ConstantPool", "[Lcom.sun.tools.classfile.CharacterRangeTable_attribute$Entry;"), "declares ctor(com.sun.tools.classfile.ConstantPool,[Lcom.sun.tools.classfile.CharacterRangeTable_attribute$Entry;)");
        check(hasCtor(c, "int", "[Lcom.sun.tools.classfile.CharacterRangeTable_attribute$Entry;"), "declares ctor(int,[Lcom.sun.tools.classfile.CharacterRangeTable_attribute$Entry;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
