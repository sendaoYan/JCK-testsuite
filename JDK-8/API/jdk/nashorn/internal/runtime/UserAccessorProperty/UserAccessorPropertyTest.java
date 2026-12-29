/*
 * @test
 * @summary jdk.nashorn.internal.runtime.UserAccessorProperty conformance: hierarchy and declared members via reflection.
 * @run main UserAccessorPropertyTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class UserAccessorPropertyTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.UserAccessorProperty");
        check(c.getName().equals("jdk.nashorn.internal.runtime.UserAccessorProperty"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.SpillProperty"), "superclass jdk.nashorn.internal.runtime.SpillProperty");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("copy"), "declares copy");
        check(ms.contains("findOwnMH_S"), "declares findOwnMH_S");
        check(ms.contains("getAccessors"), "declares getAccessors");
        check(ms.contains("getAccessorsGetter"), "declares getAccessorsGetter");
        check(ms.contains("getDoubleValue"), "declares getDoubleValue");
        check(ms.contains("getGetter"), "declares getGetter");
        check(ms.contains("getGetterFunction"), "declares getGetterFunction");
        check(ms.contains("getINVOKE_UA_GETTER"), "declares getINVOKE_UA_GETTER");
        check(ms.contains("getINVOKE_UA_SETTER"), "declares getINVOKE_UA_SETTER");
        check(ms.contains("getIntValue"), "declares getIntValue");
        check(ms.contains("getLocalType"), "declares getLocalType");
        check(ms.contains("getObjectGetterInvoker"), "declares getObjectGetterInvoker");
        check(ms.contains("getObjectSetterInvoker"), "declares getObjectSetterInvoker");
        check(ms.contains("getObjectValue"), "declares getObjectValue");
        check(ms.contains("getOptimisticGetter"), "declares getOptimisticGetter");
        check(ms.contains("getSetter"), "declares getSetter");
        check(ms.contains("getSetterFunction"), "declares getSetterFunction");
        check(ms.contains("hasGetterFunction"), "declares hasGetterFunction");
        check(ms.contains("hasSetterFunction"), "declares hasSetterFunction");
        check(ms.contains("initMethodHandles"), "declares initMethodHandles");
        check(ms.contains("invokeIntGetter"), "declares invokeIntGetter");
        check(ms.contains("invokeIntSetter"), "declares invokeIntSetter");
        check(ms.contains("invokeNumberGetter"), "declares invokeNumberGetter");
        check(ms.contains("invokeNumberSetter"), "declares invokeNumberSetter");
        check(ms.contains("invokeObjectGetter"), "declares invokeObjectGetter");
        check(ms.contains("invokeObjectSetter"), "declares invokeObjectSetter");
        check(ms.contains("setAccessors"), "declares setAccessors");
        check(ms.contains("setValue"), "declares setValue");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("INVOKE_INT_GETTER"), "declares field INVOKE_INT_GETTER");
        check(fs.contains("INVOKE_INT_SETTER"), "declares field INVOKE_INT_SETTER");
        check(fs.contains("INVOKE_NUMBER_GETTER"), "declares field INVOKE_NUMBER_GETTER");
        check(fs.contains("INVOKE_NUMBER_SETTER"), "declares field INVOKE_NUMBER_SETTER");
        check(fs.contains("INVOKE_OBJECT_GETTER"), "declares field INVOKE_OBJECT_GETTER");
        check(fs.contains("INVOKE_OBJECT_SETTER"), "declares field INVOKE_OBJECT_SETTER");
        check(fs.contains("LOOKUP"), "declares field LOOKUP");
        check(fs.contains("OBJECT_GETTER_INVOKER_KEY"), "declares field OBJECT_GETTER_INVOKER_KEY");
        check(fs.contains("OBJECT_SETTER_INVOKER_KEY"), "declares field OBJECT_SETTER_INVOKER_KEY");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(hasCtor(c, "java.lang.String", "int", "int"), "declares ctor(java.lang.String,int,int)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.UserAccessorProperty"), "declares ctor(jdk.nashorn.internal.runtime.UserAccessorProperty)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.UserAccessorProperty", "java.lang.Class"), "declares ctor(jdk.nashorn.internal.runtime.UserAccessorProperty,java.lang.Class)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
