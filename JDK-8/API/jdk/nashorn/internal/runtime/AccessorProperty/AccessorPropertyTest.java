/*
 * @test
 * @summary jdk.nashorn.internal.runtime.AccessorProperty conformance: hierarchy and declared members via reflection.
 * @run main AccessorPropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class AccessorPropertyTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.AccessorProperty");
        check(c.getName().equals("jdk.nashorn.internal.runtime.AccessorProperty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.Property"), "superclass jdk.nashorn.internal.runtime.Property");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("bindTo"), "declares bindTo");
        check(ms.contains("canChangeType"), "declares canChangeType");
        check(ms.contains("checkUndeclared"), "declares checkUndeclared");
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("create"), "declares create");
        check(ms.contains("debug"), "declares debug");
        check(ms.contains("debugInvalidate"), "declares debugInvalidate");
        check(ms.contains("debugReplace"), "declares debugReplace");
        check(ms.contains("findOwnMH_S"), "declares findOwnMH_S");
        check(ms.contains("generateSetter"), "declares generateSetter");
        check(ms.contains("getDoubleValue"), "declares getDoubleValue");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getIntValue"), "declares getIntValue");
        check(ms.contains("getObjectValue"), "declares getObjectValue");
        check(ms.contains("getOptimisticGetter"), "declares getOptimisticGetter");
        check(ms.contains("getOptimisticPrimitiveGetter"), "declares getOptimisticPrimitiveGetter");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getWiderMap"), "declares getWiderMap");
        check(ms.contains("getWiderProperty"), "declares getWiderProperty");
        check(ms.contains("initGetterSetter"), "declares initGetterSetter");
        check(ms.contains("initMethodHandles"), "declares initMethodHandles");
        check(ms.contains("initializeType"), "declares initializeType");
        check(ms.contains("invalidateSwitchPoint"), "declares invalidateSwitchPoint");
        check(ms.contains("invokeSetter"), "declares invokeSetter");
        check(ms.contains("isUndefined"), "declares isUndefined");
        check(ms.contains("needsInvalidator"), "declares needsInvalidator");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("replaceMap"), "declares replaceMap");
        check(ms.contains("setInitialValue"), "declares setInitialValue");
        check(ms.contains("setValue"), "declares setValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GETTERS_SETTERS"), "declares field GETTERS_SETTERS");
        check(fs.contains("GETTER_CACHE"), "declares field GETTER_CACHE");
        check(fs.contains("INVALIDATE_SP"), "declares field INVALIDATE_SP");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("NOOF_TYPES"), "declares field NOOF_TYPES");
        check(fs.contains("REPLACE_MAP"), "declares field REPLACE_MAP");
        check(fs.contains("objectGetter"), "declares field objectGetter");
        check(fs.contains("objectSetter"), "declares field objectSetter");
        check(fs.contains("primitiveGetter"), "declares field primitiveGetter");
        check(fs.contains("primitiveSetter"), "declares field primitiveSetter");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.lang.String", "int", "int", "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle"), "declares ctor(java.lang.String,int,int,java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle)");
        check(hasCtor(c, "java.lang.String", "int", "int", "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle", "java.lang.invoke.MethodHandle"), "declares ctor(java.lang.String,int,int,java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle,java.lang.invoke.MethodHandle)");
        check(hasCtor(c, "java.lang.String", "int", "int", "jdk.nashorn.internal.runtime.ScriptObject", "java.lang.Object"), "declares ctor(java.lang.String,int,int,jdk.nashorn.internal.runtime.ScriptObject,java.lang.Object)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.Class", "int"), "declares ctor(java.lang.String,int,java.lang.Class,int)");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.Class", "int", "java.lang.Class"), "declares ctor(java.lang.String,int,java.lang.Class,int,java.lang.Class)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.AccessorProperty"), "declares ctor(jdk.nashorn.internal.runtime.AccessorProperty)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.AccessorProperty", "java.lang.Class"), "declares ctor(jdk.nashorn.internal.runtime.AccessorProperty,java.lang.Class)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.AccessorProperty", "java.lang.Object"), "declares ctor(jdk.nashorn.internal.runtime.AccessorProperty,java.lang.Object)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
