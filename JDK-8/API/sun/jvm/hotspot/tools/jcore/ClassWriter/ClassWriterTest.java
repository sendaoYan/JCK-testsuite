/*
 * @test
 * @summary sun.jvm.hotspot.tools.jcore.ClassWriter conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.jvm.hotspot.tools.jcore.ClassWriter");
        check(c.getName().equals("sun.jvm.hotspot.tools.jcore.ClassWriter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debugMessage"), "declares debugMessage");
        check(ms.contains("extractHighShortFromInt"), "declares extractHighShortFromInt");
        check(ms.contains("extractLowShortFromInt"), "declares extractLowShortFromInt");
        check(ms.contains("hasSyntheticAttribute"), "declares hasSyntheticAttribute");
        check(ms.contains("isSynthetic"), "declares isSynthetic");
        check(ms.contains("rewriteByteCode"), "declares rewriteByteCode");
        check(ms.contains("write"), "declares write");
        check(ms.contains("writeClassAccessFlags"), "declares writeClassAccessFlags");
        check(ms.contains("writeClassAttributes"), "declares writeClassAttributes");
        check(ms.contains("writeConstantPool"), "declares writeConstantPool");
        check(ms.contains("writeFields"), "declares writeFields");
        check(ms.contains("writeGenericSignature"), "declares writeGenericSignature");
        check(ms.contains("writeIndex"), "declares writeIndex");
        check(ms.contains("writeInterfaces"), "declares writeInterfaces");
        check(ms.contains("writeMethod"), "declares writeMethod");
        check(ms.contains("writeMethods"), "declares writeMethods");
        check(ms.contains("writeSuperClass"), "declares writeSuperClass");
        check(ms.contains("writeSynthetic"), "declares writeSynthetic");
        check(ms.contains("writeThisClass"), "declares writeThisClass");
        check(ms.contains("writeVersion"), "declares writeVersion");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("_codeIndex"), "declares field _codeIndex");
        check(fs.contains("_constantValueIndex"), "declares field _constantValueIndex");
        check(fs.contains("_deprecatedIndex"), "declares field _deprecatedIndex");
        check(fs.contains("_exceptionsIndex"), "declares field _exceptionsIndex");
        check(fs.contains("_innerClassesIndex"), "declares field _innerClassesIndex");
        check(fs.contains("_lineNumberTableIndex"), "declares field _lineNumberTableIndex");
        check(fs.contains("_localVariableTableIndex"), "declares field _localVariableTableIndex");
        check(fs.contains("_signatureIndex"), "declares field _signatureIndex");
        check(fs.contains("_sourceFileIndex"), "declares field _sourceFileIndex");
        check(fs.contains("_syntheticIndex"), "declares field _syntheticIndex");
        check(fs.contains("classToIndex"), "declares field classToIndex");
        check(fs.contains("cpool"), "declares field cpool");
        check(fs.contains("dos"), "declares field dos");
        check(fs.contains("klass"), "declares field klass");
        check(fs.contains("utf8ToIndex"), "declares field utf8ToIndex");
        check(hasCtor(c, "sun.jvm.hotspot.oops.InstanceKlass", "java.io.OutputStream"), "declares ctor(sun.jvm.hotspot.oops.InstanceKlass,java.io.OutputStream)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
