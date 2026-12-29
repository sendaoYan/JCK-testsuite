/*
 * @test
 * @summary jdk.nashorn.internal.runtime.Property conformance: hierarchy and declared members via reflection.
 * @run main PropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PropertyTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.Property");
        check(c.getName().equals("jdk.nashorn.internal.runtime.Property"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFlags"), "declares addFlags");
        check(ms.contains("canChangeType"), "declares canChangeType");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("equalsWithoutType"), "declares equalsWithoutType");
        check(ms.contains("getBuiltinSwitchPoint"), "declares getBuiltinSwitchPoint");
        check(ms.contains("getDoubleValue"), "declares getDoubleValue");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getGetterFunction"), "declares getGetterFunction");
        check(ms.contains("getIntValue"), "declares getIntValue");
        check(ms.contains("getKey"), "declares getKey");
        check(ms.contains("getLocalType"), "declares getLocalType");
        check(ms.contains("getObjectValue"), "declares getObjectValue");
        check(ms.contains("getOptimisticGetter"), "declares getOptimisticGetter");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getSetterFunction"), "declares getSetterFunction");
        check(ms.contains("getSlot"), "declares getSlot");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("hasArguments"), "declares hasArguments");
        check(ms.contains("hasDualFields"), "declares hasDualFields");
        check(ms.contains("hasGetterFunction"), "declares hasGetterFunction");
        check(ms.contains("hasSetterFunction"), "declares hasSetterFunction");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("indent"), "declares indent");
        check(ms.contains("initMethodHandles"), "declares initMethodHandles");
        check(ms.contains("isBound"), "declares isBound");
        check(ms.contains("isBuiltin"), "declares isBuiltin");
        check(ms.contains("isConfigurable"), "declares isConfigurable");
        check(ms.contains("isEnumerable"), "declares isEnumerable");
        check(ms.contains("isFunctionDeclaration"), "declares isFunctionDeclaration");
        check(ms.contains("isLexicalBinding"), "declares isLexicalBinding");
        check(ms.contains("isParameter"), "declares isParameter");
        check(ms.contains("isSpill"), "declares isSpill");
        check(ms.contains("isWritable"), "declares isWritable");
        check(ms.contains("mergeFlags"), "declares mergeFlags");
        check(ms.contains("needsDeclaration"), "declares needsDeclaration");
        check(ms.contains("removeFlags"), "declares removeFlags");
        check(ms.contains("setBuiltinSwitchPoint"), "declares setBuiltinSwitchPoint");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setValue"), "declares setValue");
        check(ms.contains("toFlags"), "declares toFlags");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringShort"), "declares toStringShort");
        check(ms.contains("type"), "declares type");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DUAL_FIELDS"), "declares field DUAL_FIELDS");
        check(fs.contains("HAS_ARGUMENTS"), "declares field HAS_ARGUMENTS");
        check(fs.contains("IS_BOUND"), "declares field IS_BOUND");
        check(fs.contains("IS_BUILTIN"), "declares field IS_BUILTIN");
        check(fs.contains("IS_FUNCTION_DECLARATION"), "declares field IS_FUNCTION_DECLARATION");
        check(fs.contains("IS_LEXICAL_BINDING"), "declares field IS_LEXICAL_BINDING");
        check(fs.contains("IS_NASGEN_PRIMITIVE"), "declares field IS_NASGEN_PRIMITIVE");
        check(fs.contains("IS_PARAMETER"), "declares field IS_PARAMETER");
        check(fs.contains("MODIFY_MASK"), "declares field MODIFY_MASK");
        check(fs.contains("NEEDS_DECLARATION"), "declares field NEEDS_DECLARATION");
        check(fs.contains("NOT_CONFIGURABLE"), "declares field NOT_CONFIGURABLE");
        check(fs.contains("NOT_ENUMERABLE"), "declares field NOT_ENUMERABLE");
        check(fs.contains("NOT_WRITABLE"), "declares field NOT_WRITABLE");
        check(fs.contains("WRITABLE_ENUMERABLE_CONFIGURABLE"), "declares field WRITABLE_ENUMERABLE_CONFIGURABLE");
        check(fs.contains("builtinSwitchPoint"), "declares field builtinSwitchPoint");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("key"), "declares field key");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("slot"), "declares field slot");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Property", "int"), "declares ctor(jdk.nashorn.internal.runtime.Property,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
