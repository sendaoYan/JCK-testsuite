/*
 * @test
 * @summary jdk.nashorn.internal.codegen.ObjectClassGenerator conformance: hierarchy and declared members via reflection.
 * @run main ObjectClassGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ObjectClassGeneratorTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.ObjectClassGenerator");
        check(c.getName().equals("jdk.nashorn.internal.codegen.ObjectClassGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.logging.Loggable"), "implements jdk.nashorn.internal.runtime.logging.Loggable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addFields"), "declares addFields");
        check(ms.contains("createAllocationStrategy"), "declares createAllocationStrategy");
        check(ms.contains("createGetter"), "declares createGetter");
        check(ms.contains("createGetterInner"), "declares createGetterInner");
        check(ms.contains("createGuardBoxedPrimitiveSetter"), "declares createGuardBoxedPrimitiveSetter");
        check(ms.contains("createSetter"), "declares createSetter");
        check(ms.contains("findOwnMH"), "declares findOwnMH");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getBoxedType"), "declares getBoxedType");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDifferent"), "declares getDifferent");
        check(ms.contains("getDifferentUndefined"), "declares getDifferentUndefined");
        check(ms.contains("getFieldCount"), "declares getFieldCount");
        check(ms.contains("getFieldName"), "declares getFieldName");
        check(ms.contains("getLogger"), "declares getLogger");
        check(ms.contains("getPaddedFieldCount"), "declares getPaddedFieldCount");
        check(ms.contains("getPrefixName"), "declares getPrefixName");
        check(ms.contains("getterForType"), "declares getterForType");
        check(ms.contains("initLogger"), "declares initLogger");
        check(ms.contains("initializeToUndefined"), "declares initializeToUndefined");
        check(ms.contains("isType"), "declares isType");
        check(ms.contains("newAllocate"), "declares newAllocate");
        check(ms.contains("newClassEmitter"), "declares newClassEmitter");
        check(ms.contains("newEmptyInit"), "declares newEmptyInit");
        check(ms.contains("newInitMethod"), "declares newInitMethod");
        check(ms.contains("newInitScopeMethod"), "declares newInitScopeMethod");
        check(ms.contains("newInitScopeWithArgumentsMethod"), "declares newInitScopeWithArgumentsMethod");
        check(ms.contains("newInitWithSpillArraysMethod"), "declares newInitWithSpillArraysMethod");
        check(ms.contains("pack"), "declares pack");
        check(ms.contains("toByteArray"), "declares toByteArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("FIELD_PADDING"), "declares field FIELD_PADDING");
        check(fs.contains("FIELD_TYPES_DUAL"), "declares field FIELD_TYPES_DUAL");
        check(fs.contains("FIELD_TYPES_OBJECT"), "declares field FIELD_TYPES_OBJECT");
        check(fs.contains("GET_DIFFERENT"), "declares field GET_DIFFERENT");
        check(fs.contains("GET_DIFFERENT_UNDEFINED"), "declares field GET_DIFFERENT_UNDEFINED");
        check(fs.contains("IS_TYPE_GUARD"), "declares field IS_TYPE_GUARD");
        check(fs.contains("PACK_DOUBLE"), "declares field PACK_DOUBLE");
        check(fs.contains("PRIMITIVE_FIELD_TYPE"), "declares field PRIMITIVE_FIELD_TYPE");
        check(fs.contains("SCOPE_MARKER"), "declares field SCOPE_MARKER");
        check(fs.contains("UNPACK_DOUBLE"), "declares field UNPACK_DOUBLE");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("dualFields"), "declares field dualFields");
        check(fs.contains("initialized"), "declares field initialized");
        check(fs.contains("log"), "declares field log");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.Context,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
