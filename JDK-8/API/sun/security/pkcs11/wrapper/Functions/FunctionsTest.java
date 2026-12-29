/*
 * @test
 * @summary sun.security.pkcs11.wrapper.Functions conformance: hierarchy and declared members via reflection.
 * @run main FunctionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class FunctionsTest {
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
        Class<?> c = load("sun.security.pkcs11.wrapper.Functions");
        check(c.getName().equals("sun.security.pkcs11.wrapper.Functions"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttribute"), "declares addAttribute");
        check(ms.contains("addHashMech"), "declares addHashMech");
        check(ms.contains("addKeyType"), "declares addKeyType");
        check(ms.contains("addMGF"), "declares addMGF");
        check(ms.contains("addMapping"), "declares addMapping");
        check(ms.contains("addMech"), "declares addMech");
        check(ms.contains("addObjectClass"), "declares addObjectClass");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("getAttributeId"), "declares getAttributeId");
        check(ms.contains("getAttributeName"), "declares getAttributeName");
        check(ms.contains("getHashMechId"), "declares getHashMechId");
        check(ms.contains("getId"), "declares getId");
        check(ms.contains("getKeyId"), "declares getKeyId");
        check(ms.contains("getKeyName"), "declares getKeyName");
        check(ms.contains("getMGFId"), "declares getMGFId");
        check(ms.contains("getMGFName"), "declares getMGFName");
        check(ms.contains("getMechanismId"), "declares getMechanismId");
        check(ms.contains("getMechanismName"), "declares getMechanismName");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getObjectClassId"), "declares getObjectClassId");
        check(ms.contains("getObjectClassName"), "declares getObjectClassName");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("mechanismInfoFlagsToString"), "declares mechanismInfoFlagsToString");
        check(ms.contains("sessionInfoFlagsToString"), "declares sessionInfoFlagsToString");
        check(ms.contains("sessionStateToString"), "declares sessionStateToString");
        check(ms.contains("slotInfoFlagsToString"), "declares slotInfoFlagsToString");
        check(ms.contains("toBinaryString"), "declares toBinaryString");
        check(ms.contains("toFullHexString"), "declares toFullHexString");
        check(ms.contains("toHexString"), "declares toHexString");
        check(ms.contains("tokenInfoFlagsToString"), "declares tokenInfoFlagsToString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HEX_DIGITS"), "declares field HEX_DIGITS");
        check(fs.contains("attributeIds"), "declares field attributeIds");
        check(fs.contains("attributeNames"), "declares field attributeNames");
        check(fs.contains("hashMechIds"), "declares field hashMechIds");
        check(fs.contains("keyIds"), "declares field keyIds");
        check(fs.contains("keyNames"), "declares field keyNames");
        check(fs.contains("mechIds"), "declares field mechIds");
        check(fs.contains("mechNames"), "declares field mechNames");
        check(fs.contains("mechanismInfoFlags"), "declares field mechanismInfoFlags");
        check(fs.contains("mgfIds"), "declares field mgfIds");
        check(fs.contains("mgfNames"), "declares field mgfNames");
        check(fs.contains("objectClassIds"), "declares field objectClassIds");
        check(fs.contains("objectClassNames"), "declares field objectClassNames");
        check(fs.contains("sessionInfoFlags"), "declares field sessionInfoFlags");
        check(fs.contains("slotInfoFlags"), "declares field slotInfoFlags");
        check(fs.contains("tokenInfoFlags"), "declares field tokenInfoFlags");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
