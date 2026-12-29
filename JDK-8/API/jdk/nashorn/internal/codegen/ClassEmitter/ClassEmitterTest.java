/*
 * @test
 * @summary jdk.nashorn.internal.codegen.ClassEmitter conformance: hierarchy and declared members via reflection.
 * @run main ClassEmitterTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassEmitterTest {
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
        Class<?> c = load("jdk.nashorn.internal.codegen.ClassEmitter");
        check(c.getName().equals("jdk.nashorn.internal.codegen.ClassEmitter"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("begin"), "declares begin");
        check(ms.contains("beginMethod"), "declares beginMethod");
        check(ms.contains("clinit"), "declares clinit");
        check(ms.contains("defineCommonStatics"), "declares defineCommonStatics");
        check(ms.contains("defineCommonUtilities"), "declares defineCommonUtilities");
        check(ms.contains("defineGetArrayMethod"), "declares defineGetArrayMethod");
        check(ms.contains("disassemble"), "declares disassemble");
        check(ms.contains("end"), "declares end");
        check(ms.contains("endMethod"), "declares endMethod");
        check(ms.contains("field"), "declares field");
        check(ms.contains("getArrayMethodName"), "declares getArrayMethodName");
        check(ms.contains("getClinitCount"), "declares getClinitCount");
        check(ms.contains("getContext"), "declares getContext");
        check(ms.contains("getFieldCount"), "declares getFieldCount");
        check(ms.contains("getInitCount"), "declares getInitCount");
        check(ms.contains("getMethodCount"), "declares getMethodCount");
        check(ms.contains("getMethodNames"), "declares getMethodNames");
        check(ms.contains("getUnitClassName"), "declares getUnitClassName");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isScriptObject"), "declares isScriptObject");
        check(ms.contains("method"), "declares method");
        check(ms.contains("methodVisitor"), "declares methodVisitor");
        check(ms.contains("needGetConstantMethod"), "declares needGetConstantMethod");
        check(ms.contains("pathName"), "declares pathName");
        check(ms.contains("restOfMethod"), "declares restOfMethod");
        check(ms.contains("toByteArray"), "declares toByteArray");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEFAULT_METHOD_FLAGS"), "declares field DEFAULT_METHOD_FLAGS");
        check(fs.contains("classEnded"), "declares field classEnded");
        check(fs.contains("classStarted"), "declares field classStarted");
        check(fs.contains("clinitCount"), "declares field clinitCount");
        check(fs.contains("constantMethodNeeded"), "declares field constantMethodNeeded");
        check(fs.contains("context"), "declares field context");
        check(fs.contains("cw"), "declares field cw");
        check(fs.contains("fieldCount"), "declares field fieldCount");
        check(fs.contains("initCount"), "declares field initCount");
        check(fs.contains("methodCount"), "declares field methodCount");
        check(fs.contains("methodNames"), "declares field methodNames");
        check(fs.contains("methodsStarted"), "declares field methodsStarted");
        check(fs.contains("unitClassName"), "declares field unitClassName");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "java.lang.String", "java.lang.String", "[Ljava.lang.String;"), "declares ctor(jdk.nashorn.internal.runtime.Context,java.lang.String,java.lang.String,[Ljava.lang.String;)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "java.lang.String", "java.lang.String", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.Context,java.lang.String,java.lang.String,boolean)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.Context", "jdk.internal.org.objectweb.asm.ClassWriter"), "declares ctor(jdk.nashorn.internal.runtime.Context,jdk.internal.org.objectweb.asm.ClassWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
