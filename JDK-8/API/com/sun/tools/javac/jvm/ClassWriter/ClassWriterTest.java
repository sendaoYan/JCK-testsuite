/*
 * @test
 * @summary com.sun.tools.javac.jvm.ClassWriter conformance: hierarchy and declared members via reflection.
 * @run main ClassWriterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassWriterTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.ClassWriter");
        check(c.getName().equals("com.sun.tools.javac.jvm.ClassWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.javac.jvm.ClassFile"), "superclass com.sun.tools.javac.jvm.ClassFile");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("adjustFlags"), "declares adjustFlags");
        check(ms.contains("beginAttrs"), "declares beginAttrs");
        check(ms.contains("endAttr"), "declares endAttr");
        check(ms.contains("endAttrs"), "declares endAttrs");
        check(ms.contains("enterInner"), "declares enterInner");
        check(ms.contains("fieldName"), "declares fieldName");
        check(ms.contains("flagNames"), "declares flagNames");
        check(ms.contains("getLastModified"), "declares getLastModified");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("nameType"), "declares nameType");
        check(ms.contains("needsLocalVariableTypeEntry"), "declares needsLocalVariableTypeEntry");
        check(ms.contains("putChar"), "declares putChar");
        check(ms.contains("putInt"), "declares putInt");
        check(ms.contains("typeSig"), "declares typeSig");
        check(ms.contains("writeAttr"), "declares writeAttr");
        check(ms.contains("writeBootstrapMethods"), "declares writeBootstrapMethods");
        check(ms.contains("writeClass"), "declares writeClass");
        check(ms.contains("writeClassFile"), "declares writeClassFile");
        check(ms.contains("writeCode"), "declares writeCode");
        check(ms.contains("writeCompoundAttribute"), "declares writeCompoundAttribute");
        check(ms.contains("writeEnclosingMethodAttribute"), "declares writeEnclosingMethodAttribute");
        check(ms.contains("writeExtraClassAttributes"), "declares writeExtraClassAttributes");
        check(ms.contains("writeField"), "declares writeField");
        check(ms.contains("writeFields"), "declares writeFields");
        check(ms.contains("writeFlagAttrs"), "declares writeFlagAttrs");
        check(ms.contains("writeInnerClasses"), "declares writeInnerClasses");
        check(ms.contains("writeJavaAnnotations"), "declares writeJavaAnnotations");
        check(ms.contains("writeMemberAttrs"), "declares writeMemberAttrs");
        check(ms.contains("writeMethod"), "declares writeMethod");
        check(ms.contains("writeMethodParametersAttr"), "declares writeMethodParametersAttr");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeParameterAttrs"), "declares writeParameterAttrs");
        check(ms.contains("writePool"), "declares writePool");
        check(ms.contains("writePosition"), "declares writePosition");
        check(ms.contains("writeStackMap"), "declares writeStackMap");
        check(ms.contains("writeStackMapType"), "declares writeStackMapType");
        check(ms.contains("writeTypeAnnotation"), "declares writeTypeAnnotation");
        check(ms.contains("writeTypeAnnotations"), "declares writeTypeAnnotations");
        check(ms.contains("xClassName"), "declares xClassName");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DATA_BUF_SIZE"), "declares field DATA_BUF_SIZE");
        check(fs.contains("FULL_FRAME"), "declares field FULL_FRAME");
        check(fs.contains("MAX_LOCAL_LENGTH_DIFF"), "declares field MAX_LOCAL_LENGTH_DIFF");
        check(fs.contains("POOL_BUF_SIZE"), "declares field POOL_BUF_SIZE");
        check(fs.contains("SAME_FRAME_EXTENDED"), "declares field SAME_FRAME_EXTENDED");
        check(fs.contains("SAME_FRAME_SIZE"), "declares field SAME_FRAME_SIZE");
        check(fs.contains("SAME_LOCALS_1_STACK_ITEM_EXTENDED"), "declares field SAME_LOCALS_1_STACK_ITEM_EXTENDED");
        check(fs.contains("awriter"), "declares field awriter");
        check(fs.contains("bootstrapMethods"), "declares field bootstrapMethods");
        check(fs.contains("classWriterKey"), "declares field classWriterKey");
        check(fs.contains("databuf"), "declares field databuf");
        check(fs.contains("debugstackmap"), "declares field debugstackmap");
        check(fs.contains("dumpClassModifiers"), "declares field dumpClassModifiers");
        check(fs.contains("dumpFieldModifiers"), "declares field dumpFieldModifiers");
        check(fs.contains("dumpInnerClassModifiers"), "declares field dumpInnerClassModifiers");
        check(fs.contains("dumpMethodModifiers"), "declares field dumpMethodModifiers");
        check(fs.contains("emitSourceFile"), "declares field emitSourceFile");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("flagName"), "declares field flagName");
        check(fs.contains("genCrt"), "declares field genCrt");
        check(fs.contains("innerClasses"), "declares field innerClasses");
        check(fs.contains("innerClassesQueue"), "declares field innerClassesQueue");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("pool"), "declares field pool");
        check(fs.contains("poolbuf"), "declares field poolbuf");
        check(fs.contains("retrofit"), "declares field retrofit");
        check(fs.contains("scramble"), "declares field scramble");
        check(fs.contains("scrambleAll"), "declares field scrambleAll");
        check(fs.contains("signatureGen"), "declares field signatureGen");
        check(fs.contains("source"), "declares field source");
        check(fs.contains("target"), "declares field target");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("verbose"), "declares field verbose");
        check(hasCtor(c, "com.sun.tools.javac.util.Context"), "declares ctor(com.sun.tools.javac.util.Context)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
