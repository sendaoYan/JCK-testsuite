/*
 * @test
 * @summary sun.tools.java.Type conformance: hierarchy and declared members via reflection.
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
        Class<?> c = load("sun.tools.java.Type");
        check(c.getName().equals("sun.tools.java.Type"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.tools.java.Constants"), "implements sun.tools.java.Constants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("changeClassName"), "declares changeClassName");
        check(ms.contains("equalArguments"), "declares equalArguments");
        check(ms.contains("getArgumentTypes"), "declares getArgumentTypes");
        check(ms.contains("getArrayDimension"), "declares getArrayDimension");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getElementType"), "declares getElementType");
        check(ms.contains("getReturnType"), "declares getReturnType");
        check(ms.contains("getTypeCode"), "declares getTypeCode");
        check(ms.contains("getTypeCodeOffset"), "declares getTypeCodeOffset");
        check(ms.contains("getTypeMask"), "declares getTypeMask");
        check(ms.contains("getTypeSignature"), "declares getTypeSignature");
        check(ms.contains("inMask"), "declares inMask");
        check(ms.contains("isType"), "declares isType");
        check(ms.contains("isVoidArray"), "declares isVoidArray");
        check(ms.contains("mangleInnerType"), "declares mangleInnerType");
        check(ms.contains("stackSize"), "declares stackSize");
        check(ms.contains("tArray"), "declares tArray");
        check(ms.contains("tClass"), "declares tClass");
        check(ms.contains("tMethod"), "declares tMethod");
        check(ms.contains("tType"), "declares tType");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("typeString"), "declares typeString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("noArgs"), "declares field noArgs");
        check(fs.contains("tBoolean"), "declares field tBoolean");
        check(fs.contains("tByte"), "declares field tByte");
        check(fs.contains("tChar"), "declares field tChar");
        check(fs.contains("tClassDesc"), "declares field tClassDesc");
        check(fs.contains("tCloneable"), "declares field tCloneable");
        check(fs.contains("tDouble"), "declares field tDouble");
        check(fs.contains("tError"), "declares field tError");
        check(fs.contains("tFloat"), "declares field tFloat");
        check(fs.contains("tInt"), "declares field tInt");
        check(fs.contains("tLong"), "declares field tLong");
        check(fs.contains("tNull"), "declares field tNull");
        check(fs.contains("tObject"), "declares field tObject");
        check(fs.contains("tPackage"), "declares field tPackage");
        check(fs.contains("tSerializable"), "declares field tSerializable");
        check(fs.contains("tShort"), "declares field tShort");
        check(fs.contains("tString"), "declares field tString");
        check(fs.contains("tVoid"), "declares field tVoid");
        check(fs.contains("typeCode"), "declares field typeCode");
        check(fs.contains("typeHash"), "declares field typeHash");
        check(fs.contains("typeSig"), "declares field typeSig");
        check(hasCtor(c, "int", "java.lang.String"), "declares ctor(int,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
