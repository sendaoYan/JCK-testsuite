/*
 * @test
 * @summary sun.jvm.hotspot.debugger.cdbg.Type conformance: hierarchy and declared members via reflection.
 * @run main TypeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.cdbg.Type");
        check(c.getName().equals("sun.jvm.hotspot.debugger.cdbg.Type"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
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
        check(ms.contains("isMemberFunction"), "declares isMemberFunction");
        check(ms.contains("isPointer"), "declares isPointer");
        check(ms.contains("isRef"), "declares isRef");
        check(ms.contains("isVoid"), "declares isVoid");
        check(ms.contains("isVolatile"), "declares isVolatile");
        check(ms.contains("iterateObject"), "declares iterateObject");
        check(ms.contains("toString"), "declares toString");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
