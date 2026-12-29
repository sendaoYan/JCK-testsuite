/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.basic.BasicType conformance: hierarchy and declared members via reflection.
 * @run main BasicTypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicTypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.basic.BasicType");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.basic.BasicType"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.CVAttributes"), "implements sun.jvm.hotspot.debugger.cdbg.CVAttributes");
        check(in.contains("sun.jvm.hotspot.debugger.cdbg.Type"), "implements sun.jvm.hotspot.debugger.cdbg.Type");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addCVVariant"), "declares addCVVariant");
        check(ms.contains("asArray"), "declares asArray");
        check(ms.contains("asBit"), "declares asBit");
        check(ms.contains("asCompound"), "declares asCompound");
        check(ms.contains("asDouble"), "declares asDouble");
        check(ms.contains("asEnum"), "declares asEnum");
        check(ms.contains("asFloat"), "declares asFloat");
        check(ms.contains("asFunction"), "declares asFunction");
        check(ms.contains("asInt"), "declares asInt");
        check(ms.contains("asMemberFunction"), "declares asMemberFunction");
        check(ms.contains("asPointer"), "declares asPointer");
        check(ms.contains("asRef"), "declares asRef");
        check(ms.contains("asVoid"), "declares asVoid");
        check(ms.contains("createCVVariant"), "declares createCVVariant");
        check(ms.contains("findCVVariant"), "declares findCVVariant");
        check(ms.contains("getCVAttributes"), "declares getCVAttributes");
        check(ms.contains("getCVVariant"), "declares getCVVariant");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isBit"), "declares isBit");
        check(ms.contains("isCompound"), "declares isCompound");
        check(ms.contains("isConst"), "declares isConst");
        check(ms.contains("isDouble"), "declares isDouble");
        check(ms.contains("isEnum"), "declares isEnum");
        check(ms.contains("isFloat"), "declares isFloat");
        check(ms.contains("isFunction"), "declares isFunction");
        check(ms.contains("isInt"), "declares isInt");
        check(ms.contains("isLazy"), "declares isLazy");
        check(ms.contains("isMemberFunction"), "declares isMemberFunction");
        check(ms.contains("isPointer"), "declares isPointer");
        check(ms.contains("isRef"), "declares isRef");
        check(ms.contains("isVoid"), "declares isVoid");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("resolveTypes"), "declares resolveTypes");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("visit"), "declares visit");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("cvAttributes"), "declares field cvAttributes");
        check(fs.contains("cvVariants"), "declares field cvVariants");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("size"), "declares field size");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
