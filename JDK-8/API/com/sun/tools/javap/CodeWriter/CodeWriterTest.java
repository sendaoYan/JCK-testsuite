/*
 * @test
 * @summary com.sun.tools.javap.CodeWriter conformance: hierarchy and declared members via reflection.
 * @run main CodeWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class CodeWriterTest {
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
        Class<?> c = load("com.sun.tools.javap.CodeWriter");
        check(c.getName().equals("com.sun.tools.javap.CodeWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javap.BasicWriter"), "superclass com.sun.tools.javap.BasicWriter");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getDetailWriters"), "declares getDetailWriters");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("printConstant"), "declares printConstant");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeExceptionTable"), "declares writeExceptionTable");
        check(ms.contains("writeInstr"), "declares writeInstr");
        check(ms.contains("writeInstrs"), "declares writeInstrs");
        check(ms.contains("writeVerboseHeader"), "declares writeVerboseHeader");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("attrWriter"), "declares field attrWriter");
        check(fs.contains("classWriter"), "declares field classWriter");
        check(fs.contains("constantWriter"), "declares field constantWriter");
        check(fs.contains("instructionPrinter"), "declares field instructionPrinter");
        check(fs.contains("localVariableTableWriter"), "declares field localVariableTableWriter");
        check(fs.contains("localVariableTypeTableWriter"), "declares field localVariableTypeTableWriter");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("sourceWriter"), "declares field sourceWriter");
        check(fs.contains("stackMapWriter"), "declares field stackMapWriter");
        check(fs.contains("tryBlockWriter"), "declares field tryBlockWriter");
        check(fs.contains("typeAnnotationWriter"), "declares field typeAnnotationWriter");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
