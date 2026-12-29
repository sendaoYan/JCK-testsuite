/*
 * @test
 * @summary sun.jvm.hotspot.compiler.OopMapValue conformance: hierarchy and declared members via reflection.
 * @run main OopMapValueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OopMapValueTest {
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
        Class<?> c = load("sun.jvm.hotspot.compiler.OopMapValue");
        check(c.getName().equals("sun.jvm.hotspot.compiler.OopMapValue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getContentReg"), "declares getContentReg");
        check(ms.contains("getReg"), "declares getReg");
        check(ms.contains("getStackOffset"), "declares getStackOffset");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getValue"), "declares getValue");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isCalleeSaved"), "declares isCalleeSaved");
        check(ms.contains("isDerivedOop"), "declares isDerivedOop");
        check(ms.contains("isNarrowOop"), "declares isNarrowOop");
        check(ms.contains("isOop"), "declares isOop");
        check(ms.contains("isRegisterLoc"), "declares isRegisterLoc");
        check(ms.contains("isStackLoc"), "declares isStackLoc");
        check(ms.contains("isValue"), "declares isValue");
        check(ms.contains("readFrom"), "declares readFrom");
        check(ms.contains("setContentReg"), "declares setContentReg");
        check(ms.contains("setReg"), "declares setReg");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setValue"), "declares setValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CALLEE_SAVED_VALUE"), "declares field CALLEE_SAVED_VALUE");
        check(fs.contains("DERIVED_OOP_VALUE"), "declares field DERIVED_OOP_VALUE");
        check(fs.contains("NARROWOOP_VALUE"), "declares field NARROWOOP_VALUE");
        check(fs.contains("OOP_VALUE"), "declares field OOP_VALUE");
        check(fs.contains("REGISTER_BITS"), "declares field REGISTER_BITS");
        check(fs.contains("REGISTER_MASK"), "declares field REGISTER_MASK");
        check(fs.contains("REGISTER_MASK_IN_PLACE"), "declares field REGISTER_MASK_IN_PLACE");
        check(fs.contains("REGISTER_SHIFT"), "declares field REGISTER_SHIFT");
        check(fs.contains("TYPE_BITS"), "declares field TYPE_BITS");
        check(fs.contains("TYPE_MASK"), "declares field TYPE_MASK");
        check(fs.contains("TYPE_MASK_IN_PLACE"), "declares field TYPE_MASK_IN_PLACE");
        check(fs.contains("TYPE_SHIFT"), "declares field TYPE_SHIFT");
        check(fs.contains("UNUSED_VALUE"), "declares field UNUSED_VALUE");
        check(fs.contains("VALUE_VALUE"), "declares field VALUE_VALUE");
        check(fs.contains("contentReg"), "declares field contentReg");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "sun.jvm.hotspot.code.CompressedReadStream"), "declares ctor(sun.jvm.hotspot.code.CompressedReadStream)");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.VMReg", "sun.jvm.hotspot.compiler.OopMapValue$OopTypes"), "declares ctor(sun.jvm.hotspot.runtime.VMReg,sun.jvm.hotspot.compiler.OopMapValue$OopTypes)");
        check(hasCtor(c, "sun.jvm.hotspot.runtime.VMReg", "sun.jvm.hotspot.compiler.OopMapValue$OopTypes", "sun.jvm.hotspot.runtime.VMReg"), "declares ctor(sun.jvm.hotspot.runtime.VMReg,sun.jvm.hotspot.compiler.OopMapValue$OopTypes,sun.jvm.hotspot.runtime.VMReg)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
