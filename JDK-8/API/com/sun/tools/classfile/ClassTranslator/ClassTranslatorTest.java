/*
 * @test
 * @summary com.sun.tools.classfile.ClassTranslator conformance: hierarchy and declared members via reflection.
 * @run main ClassTranslatorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassTranslatorTest {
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
        Class<?> c = load("com.sun.tools.classfile.ClassTranslator");
        check(c.getName().equals("com.sun.tools.classfile.ClassTranslator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("com.sun.tools.classfile.ConstantPool$Visitor"), "implements com.sun.tools.classfile.ConstantPool$Visitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("equal"), "declares equal");
        check(ms.contains("translate"), "declares translate");
        check(ms.contains("translateAttributes"), "declares translateAttributes");
        check(ms.contains("translateMethods"), "declares translateMethods");
        check(ms.contains("visitClass"), "declares visitClass");
        check(ms.contains("visitDouble"), "declares visitDouble");
        check(ms.contains("visitFieldref"), "declares visitFieldref");
        check(ms.contains("visitFloat"), "declares visitFloat");
        check(ms.contains("visitInteger"), "declares visitInteger");
        check(ms.contains("visitInterfaceMethodref"), "declares visitInterfaceMethodref");
        check(ms.contains("visitInvokeDynamic"), "declares visitInvokeDynamic");
        check(ms.contains("visitLong"), "declares visitLong");
        check(ms.contains("visitMethodHandle"), "declares visitMethodHandle");
        check(ms.contains("visitMethodType"), "declares visitMethodType");
        check(ms.contains("visitMethodref"), "declares visitMethodref");
        check(ms.contains("visitNameAndType"), "declares visitNameAndType");
        check(ms.contains("visitString"), "declares visitString");
        check(ms.contains("visitUtf8"), "declares visitUtf8");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
