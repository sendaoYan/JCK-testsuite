/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.java.JavaStructureMember conformance: hierarchy and declared members via reflection.
 * @run main JavaStructureMemberTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaStructureMemberTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.java.JavaStructureMember");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.java.JavaStructureMember"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getConstructorPos"), "declares getConstructorPos");
        check(ms.contains("getDeclaringClass"), "declares getDeclaringClass");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getOwner"), "declares getOwner");
        check(ms.contains("getReadMethod"), "declares getReadMethod");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getWriteMethod"), "declares getWriteMethod");
        check(ms.contains("isInherited"), "declares isInherited");
        check(ms.contains("isPublic"), "declares isPublic");
        check(ms.contains("setConstructorPos"), "declares setConstructorPos");
        check(ms.contains("setDeclaringClass"), "declares setDeclaringClass");
        check(ms.contains("setInherited"), "declares setInherited");
        check(ms.contains("setName"), "declares setName");
        check(ms.contains("setOwner"), "declares setOwner");
        check(ms.contains("setPublic"), "declares setPublic");
        check(ms.contains("setReadMethod"), "declares setReadMethod");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setWriteMethod"), "declares setWriteMethod");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("constructorPos"), "declares field constructorPos");
        check(fs.contains("declaringClass"), "declares field declaringClass");
        check(fs.contains("isInherited"), "declares field isInherited");
        check(fs.contains("isPublic"), "declares field isPublic");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("owner"), "declares field owner");
        check(fs.contains("readMethod"), "declares field readMethod");
        check(fs.contains("type"), "declares field type");
        check(fs.contains("writeMethod"), "declares field writeMethod");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.ws.processor.model.java.JavaType", "java.lang.Object"), "declares ctor(java.lang.String,com.sun.tools.internal.ws.processor.model.java.JavaType,java.lang.Object)");
        check(hasCtor(c, "java.lang.String", "com.sun.tools.internal.ws.processor.model.java.JavaType", "java.lang.Object", "boolean"), "declares ctor(java.lang.String,com.sun.tools.internal.ws.processor.model.java.JavaType,java.lang.Object,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
