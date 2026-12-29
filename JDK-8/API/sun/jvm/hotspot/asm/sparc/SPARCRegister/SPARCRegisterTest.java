/*
 * @test
 * @summary sun.jvm.hotspot.asm.sparc.SPARCRegister conformance: hierarchy and declared members via reflection.
 * @run main SPARCRegisterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SPARCRegisterTest {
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
        Class<?> c = load("sun.jvm.hotspot.asm.sparc.SPARCRegister");
        check(c.getName().equals("sun.jvm.hotspot.asm.sparc.SPARCRegister"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.asm.Register"), "superclass sun.jvm.hotspot.asm.Register");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("afterRestore"), "declares afterRestore");
        check(ms.contains("afterSave"), "declares afterSave");
        check(ms.contains("getNumberOfRegisters"), "declares getNumberOfRegisters");
        check(ms.contains("isFloat"), "declares isFloat");
        check(ms.contains("isFramePointer"), "declares isFramePointer");
        check(ms.contains("isGlobal"), "declares isGlobal");
        check(ms.contains("isIn"), "declares isIn");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isOut"), "declares isOut");
        check(ms.contains("isStackPointer"), "declares isStackPointer");
        check(ms.contains("isV9Only"), "declares isV9Only");
        check(ms.contains("spOffsetInSavedWindow"), "declares spOffsetInSavedWindow");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GLOBAL_BASE"), "declares field GLOBAL_BASE");
        check(fs.contains("IN_BASE"), "declares field IN_BASE");
        check(fs.contains("IN_SP_WORD_OFFSET"), "declares field IN_SP_WORD_OFFSET");
        check(fs.contains("LOCAL_BASE"), "declares field LOCAL_BASE");
        check(fs.contains("LOCAL_SP_WORD_OFFSET"), "declares field LOCAL_SP_WORD_OFFSET");
        check(fs.contains("OUT_BASE"), "declares field OUT_BASE");
        check(fs.contains("nofRegisters"), "declares field nofRegisters");
        check(hasCtor(c, "int"), "declares ctor(int)");
        check(hasCtor(c, "sun.jvm.hotspot.asm.sparc.SPARCRegisterType", "int"), "declares ctor(sun.jvm.hotspot.asm.sparc.SPARCRegisterType,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
