/*
 * @test
 * @summary com.sun.tools.javac.util.Names conformance: hierarchy and declared members via reflection.
 * @run main NamesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NamesTest {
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
        Class<?> c = load("com.sun.tools.javac.util.Names");
        check(c.getName().equals("com.sun.tools.javac.util.Names"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createTable"), "declares createTable");
        check(ms.contains("dispose"), "declares dispose");
        check(ms.contains("fromChars"), "declares fromChars");
        check(ms.contains("fromString"), "declares fromString");
        check(ms.contains("fromUtf"), "declares fromUtf");
        check(ms.contains("instance"), "declares instance");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ANNOTATION_TYPE"), "declares field ANNOTATION_TYPE");
        check(fs.contains("Annotation"), "declares field Annotation");
        check(fs.contains("AnnotationDefault"), "declares field AnnotationDefault");
        check(fs.contains("Array"), "declares field Array");
        check(fs.contains("BootstrapMethods"), "declares field BootstrapMethods");
        check(fs.contains("Bound"), "declares field Bound");
        check(fs.contains("Bridge"), "declares field Bridge");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("CONSTRUCTOR"), "declares field CONSTRUCTOR");
        check(fs.contains("CharacterRangeTable"), "declares field CharacterRangeTable");
        check(fs.contains("Code"), "declares field Code");
        check(fs.contains("CompilationID"), "declares field CompilationID");
        check(fs.contains("ConstantValue"), "declares field ConstantValue");
        check(fs.contains("Deprecated"), "declares field Deprecated");
        check(fs.contains("EnclosingMethod"), "declares field EnclosingMethod");
        check(fs.contains("Enum"), "declares field Enum");
        check(fs.contains("Exceptions"), "declares field Exceptions");
        check(fs.contains("FIELD"), "declares field FIELD");
        check(fs.contains("InnerClasses"), "declares field InnerClasses");
        check(fs.contains("LOCAL_VARIABLE"), "declares field LOCAL_VARIABLE");
        check(fs.contains("LineNumberTable"), "declares field LineNumberTable");
        check(fs.contains("LocalVariableTable"), "declares field LocalVariableTable");
        check(fs.contains("LocalVariableTypeTable"), "declares field LocalVariableTypeTable");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("Method"), "declares field Method");
        check(fs.contains("MethodParameters"), "declares field MethodParameters");
        check(fs.contains("PACKAGE"), "declares field PACKAGE");
        check(fs.contains("PARAMETER"), "declares field PARAMETER");
        check(fs.contains("RUNTIME"), "declares field RUNTIME");
        check(fs.contains("RuntimeInvisibleAnnotations"), "declares field RuntimeInvisibleAnnotations");
        check(fs.contains("RuntimeInvisibleParameterAnnotations"), "declares field RuntimeInvisibleParameterAnnotations");
        check(fs.contains("RuntimeInvisibleTypeAnnotations"), "declares field RuntimeInvisibleTypeAnnotations");
        check(fs.contains("RuntimeVisibleAnnotations"), "declares field RuntimeVisibleAnnotations");
        check(fs.contains("RuntimeVisibleParameterAnnotations"), "declares field RuntimeVisibleParameterAnnotations");
        check(fs.contains("RuntimeVisibleTypeAnnotations"), "declares field RuntimeVisibleTypeAnnotations");
        check(fs.contains("SOURCE"), "declares field SOURCE");
        check(fs.contains("Signature"), "declares field Signature");
        check(fs.contains("SourceFile"), "declares field SourceFile");
        check(fs.contains("SourceID"), "declares field SourceID");
        check(fs.contains("StackMap"), "declares field StackMap");
        check(fs.contains("StackMapTable"), "declares field StackMapTable");
        check(fs.contains("Synthetic"), "declares field Synthetic");
        check(fs.contains("T"), "declares field T");
        check(fs.contains("TYPE"), "declares field TYPE");
        check(fs.contains("TYPE_PARAMETER"), "declares field TYPE_PARAMETER");
        check(fs.contains("TYPE_USE"), "declares field TYPE_USE");
        check(fs.contains("Value"), "declares field Value");
        check(fs.contains("Varargs"), "declares field Varargs");
        check(fs.contains("_class"), "declares field _class");
        check(fs.contains("_default"), "declares field _default");
        check(fs.contains("_name"), "declares field _name");
        check(fs.contains("_super"), "declares field _super");
        check(fs.contains("_this"), "declares field _this");
        check(fs.contains("addSuppressed"), "declares field addSuppressed");
        check(fs.contains("altMetafactory"), "declares field altMetafactory");
        check(fs.contains("any"), "declares field any");
        check(fs.contains("append"), "declares field append");
        check(fs.contains("asterisk"), "declares field asterisk");
        check(fs.contains("clinit"), "declares field clinit");
        check(fs.contains("clone"), "declares field clone");
        check(fs.contains("close"), "declares field close");
        check(fs.contains("comma"), "declares field comma");
        check(fs.contains("compareTo"), "declares field compareTo");
        check(fs.contains("deprecated"), "declares field deprecated");
        check(fs.contains("deserializeLambda"), "declares field deserializeLambda");
        check(fs.contains("desiredAssertionStatus"), "declares field desiredAssertionStatus");
        check(fs.contains("dollarThis"), "declares field dollarThis");
        check(fs.contains("empty"), "declares field empty");
        check(fs.contains("equals"), "declares field equals");
        check(fs.contains("error"), "declares field error");
        check(fs.contains("ex"), "declares field ex");
        check(fs.contains("family"), "declares field family");
        check(fs.contains("finalize"), "declares field finalize");
        check(fs.contains("forName"), "declares field forName");
        check(fs.contains("getClass"), "declares field getClass");
        check(fs.contains("getClassLoader"), "declares field getClassLoader");
        check(fs.contains("getComponentType"), "declares field getComponentType");
        check(fs.contains("getDeclaringClass"), "declares field getDeclaringClass");
        check(fs.contains("getMessage"), "declares field getMessage");
        check(fs.contains("hasNext"), "declares field hasNext");
        check(fs.contains("hashCode"), "declares field hashCode");
        check(fs.contains("hyphen"), "declares field hyphen");
        check(fs.contains("init"), "declares field init");
        check(fs.contains("initCause"), "declares field initCause");
        check(fs.contains("iterator"), "declares field iterator");
        check(fs.contains("java_io_Serializable"), "declares field java_io_Serializable");
        check(fs.contains("java_lang"), "declares field java_lang");
        check(fs.contains("java_lang_AutoCloseable"), "declares field java_lang_AutoCloseable");
        check(fs.contains("java_lang_Class"), "declares field java_lang_Class");
        check(fs.contains("java_lang_Cloneable"), "declares field java_lang_Cloneable");
        check(fs.contains("java_lang_Enum"), "declares field java_lang_Enum");
        check(fs.contains("java_lang_Object"), "declares field java_lang_Object");
        check(fs.contains("java_lang_invoke_MethodHandle"), "declares field java_lang_invoke_MethodHandle");
        check(fs.contains("lambda"), "declares field lambda");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("metafactory"), "declares field metafactory");
        check(fs.contains("namesKey"), "declares field namesKey");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("one"), "declares field one");
        check(fs.contains("ordinal"), "declares field ordinal");
        check(fs.contains("package_info"), "declares field package_info");
        check(fs.contains("period"), "declares field period");
        check(fs.contains("semicolon"), "declares field semicolon");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("slash"), "declares field slash");
        check(fs.contains("slashequals"), "declares field slashequals");
        check(fs.contains("table"), "declares field table");
        check(fs.contains("toString"), "declares field toString");
        check(fs.contains("value"), "declares field value");
        check(fs.contains("valueOf"), "declares field valueOf");
        check(fs.contains("values"), "declares field values");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
