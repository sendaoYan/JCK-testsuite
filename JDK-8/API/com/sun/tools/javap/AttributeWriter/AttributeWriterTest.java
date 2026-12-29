/*
 * @test
 * @summary com.sun.tools.javap.AttributeWriter conformance: hierarchy and declared members via reflection.
 * @run main AttributeWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttributeWriterTest {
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
        Class<?> c = load("com.sun.tools.javap.AttributeWriter");
        check(c.getName().equals("com.sun.tools.javap.AttributeWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javap.BasicWriter"), "superclass com.sun.tools.javap.BasicWriter");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.classfile.Attribute$Visitor"), "implements com.sun.tools.classfile.Attribute$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getInnerName"), "declares getInnerName");
        check(ms.contains("getJavaClassName"), "declares getJavaClassName");
        check(ms.contains("getJavaException"), "declares getJavaException");
        check(ms.contains("getJavaName"), "declares getJavaName");
        check(ms.contains("getMethodName"), "declares getMethodName");
        check(ms.contains("getSignature"), "declares getSignature");
        check(ms.contains("getSourceFile"), "declares getSourceFile");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("toHex"), "declares toHex");
        check(ms.contains("visitAnnotationDefault"), "declares visitAnnotationDefault");
        check(ms.contains("visitBootstrapMethods"), "declares visitBootstrapMethods");
        check(ms.contains("visitCharacterRangeTable"), "declares visitCharacterRangeTable");
        check(ms.contains("visitCode"), "declares visitCode");
        check(ms.contains("visitCompilationID"), "declares visitCompilationID");
        check(ms.contains("visitConstantValue"), "declares visitConstantValue");
        check(ms.contains("visitDefault"), "declares visitDefault");
        check(ms.contains("visitDeprecated"), "declares visitDeprecated");
        check(ms.contains("visitEnclosingMethod"), "declares visitEnclosingMethod");
        check(ms.contains("visitExceptions"), "declares visitExceptions");
        check(ms.contains("visitInnerClasses"), "declares visitInnerClasses");
        check(ms.contains("visitLineNumberTable"), "declares visitLineNumberTable");
        check(ms.contains("visitLocalVariableTable"), "declares visitLocalVariableTable");
        check(ms.contains("visitLocalVariableTypeTable"), "declares visitLocalVariableTypeTable");
        check(ms.contains("visitMethodParameters"), "declares visitMethodParameters");
        check(ms.contains("visitRuntimeInvisibleAnnotations"), "declares visitRuntimeInvisibleAnnotations");
        check(ms.contains("visitRuntimeInvisibleParameterAnnotations"), "declares visitRuntimeInvisibleParameterAnnotations");
        check(ms.contains("visitRuntimeInvisibleTypeAnnotations"), "declares visitRuntimeInvisibleTypeAnnotations");
        check(ms.contains("visitRuntimeVisibleAnnotations"), "declares visitRuntimeVisibleAnnotations");
        check(ms.contains("visitRuntimeVisibleParameterAnnotations"), "declares visitRuntimeVisibleParameterAnnotations");
        check(ms.contains("visitRuntimeVisibleTypeAnnotations"), "declares visitRuntimeVisibleTypeAnnotations");
        check(ms.contains("visitSignature"), "declares visitSignature");
        check(ms.contains("visitSourceDebugExtension"), "declares visitSourceDebugExtension");
        check(ms.contains("visitSourceFile"), "declares visitSourceFile");
        check(ms.contains("visitSourceID"), "declares visitSourceID");
        check(ms.contains("visitStackMap"), "declares visitStackMap");
        check(ms.contains("visitStackMapTable"), "declares visitStackMapTable");
        check(ms.contains("visitSynthetic"), "declares visitSynthetic");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeInnerClassHeader"), "declares writeInnerClassHeader");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("annotationWriter"), "declares field annotationWriter");
        check(fs.contains("codeWriter"), "declares field codeWriter");
        check(fs.contains("constantWriter"), "declares field constantWriter");
        check(fs.contains("constant_pool"), "declares field constant_pool");
        check(fs.contains("format"), "declares field format");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("owner"), "declares field owner");
        check(hasCtor(c, "com.sun.tools.javap.Context"), "declares ctor(com.sun.tools.javap.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
