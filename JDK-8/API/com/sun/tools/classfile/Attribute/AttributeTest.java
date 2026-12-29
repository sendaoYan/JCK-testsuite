/*
 * @test
 * @summary com.sun.tools.classfile.Attribute conformance: hierarchy and declared members via reflection.
 * @run main AttributeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AttributeTest {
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
        Class<?> c = load("com.sun.tools.classfile.Attribute");
        check(c.getName().equals("com.sun.tools.classfile.Attribute"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("byteLength"), "declares byteLength");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("read"), "declares read");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AnnotationDefault"), "declares field AnnotationDefault");
        check(fs.contains("BootstrapMethods"), "declares field BootstrapMethods");
        check(fs.contains("CharacterRangeTable"), "declares field CharacterRangeTable");
        check(fs.contains("Code"), "declares field Code");
        check(fs.contains("CompilationID"), "declares field CompilationID");
        check(fs.contains("ConstantValue"), "declares field ConstantValue");
        check(fs.contains("Deprecated"), "declares field Deprecated");
        check(fs.contains("EnclosingMethod"), "declares field EnclosingMethod");
        check(fs.contains("Exceptions"), "declares field Exceptions");
        check(fs.contains("InnerClasses"), "declares field InnerClasses");
        check(fs.contains("LineNumberTable"), "declares field LineNumberTable");
        check(fs.contains("LocalVariableTable"), "declares field LocalVariableTable");
        check(fs.contains("LocalVariableTypeTable"), "declares field LocalVariableTypeTable");
        check(fs.contains("MethodParameters"), "declares field MethodParameters");
        check(fs.contains("RuntimeInvisibleAnnotations"), "declares field RuntimeInvisibleAnnotations");
        check(fs.contains("RuntimeInvisibleParameterAnnotations"), "declares field RuntimeInvisibleParameterAnnotations");
        check(fs.contains("RuntimeInvisibleTypeAnnotations"), "declares field RuntimeInvisibleTypeAnnotations");
        check(fs.contains("RuntimeVisibleAnnotations"), "declares field RuntimeVisibleAnnotations");
        check(fs.contains("RuntimeVisibleParameterAnnotations"), "declares field RuntimeVisibleParameterAnnotations");
        check(fs.contains("RuntimeVisibleTypeAnnotations"), "declares field RuntimeVisibleTypeAnnotations");
        check(fs.contains("Signature"), "declares field Signature");
        check(fs.contains("SourceDebugExtension"), "declares field SourceDebugExtension");
        check(fs.contains("SourceFile"), "declares field SourceFile");
        check(fs.contains("SourceID"), "declares field SourceID");
        check(fs.contains("StackMap"), "declares field StackMap");
        check(fs.contains("StackMapTable"), "declares field StackMapTable");
        check(fs.contains("Synthetic"), "declares field Synthetic");
        check(fs.contains("attribute_length"), "declares field attribute_length");
        check(fs.contains("attribute_name_index"), "declares field attribute_name_index");
        check(hasCtor(c, "int", "int"), "declares ctor(int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
