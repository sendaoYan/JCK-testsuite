/*
 * @test
 * @summary sun.jvm.hotspot.types.basic.BasicTypeDataBase conformance: hierarchy and declared members via reflection.
 * @run main BasicTypeDataBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BasicTypeDataBaseTest {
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
        Class<?> c = load("sun.jvm.hotspot.types.basic.BasicTypeDataBase");
        check(c.getName().equals("sun.jvm.hotspot.types.basic.BasicTypeDataBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.types.TypeDataBase"), "implements sun.jvm.hotspot.types.TypeDataBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addIntConstant"), "declares addIntConstant");
        check(ms.contains("addLongConstant"), "declares addLongConstant");
        check(ms.contains("addType"), "declares addType");
        check(ms.contains("addressTypeIsEqualToType"), "declares addressTypeIsEqualToType");
        check(ms.contains("cIntegerTypeMaxValue"), "declares cIntegerTypeMaxValue");
        check(ms.contains("cIntegerTypeMinValue"), "declares cIntegerTypeMinValue");
        check(ms.contains("findDynamicTypeForAddress"), "declares findDynamicTypeForAddress");
        check(ms.contains("getAddressSize"), "declares getAddressSize");
        check(ms.contains("getIntConstants"), "declares getIntConstants");
        check(ms.contains("getJBooleanType"), "declares getJBooleanType");
        check(ms.contains("getJByteType"), "declares getJByteType");
        check(ms.contains("getJCharType"), "declares getJCharType");
        check(ms.contains("getJDoubleType"), "declares getJDoubleType");
        check(ms.contains("getJFloatType"), "declares getJFloatType");
        check(ms.contains("getJIntType"), "declares getJIntType");
        check(ms.contains("getJLongType"), "declares getJLongType");
        check(ms.contains("getJShortType"), "declares getJShortType");
        check(ms.contains("getLongConstants"), "declares getLongConstants");
        check(ms.contains("getOopSize"), "declares getOopSize");
        check(ms.contains("getTypes"), "declares getTypes");
        check(ms.contains("guessTypeForAddress"), "declares guessTypeForAddress");
        check(ms.contains("lookupIntConstant"), "declares lookupIntConstant");
        check(ms.contains("lookupLongConstant"), "declares lookupLongConstant");
        check(ms.contains("lookupType"), "declares lookupType");
        check(ms.contains("removeIntConstant"), "declares removeIntConstant");
        check(ms.contains("removeLongConstant"), "declares removeLongConstant");
        check(ms.contains("removeType"), "declares removeType");
        check(ms.contains("setJBooleanType"), "declares setJBooleanType");
        check(ms.contains("setJByteType"), "declares setJByteType");
        check(ms.contains("setJCharType"), "declares setJCharType");
        check(ms.contains("setJDoubleType"), "declares setJDoubleType");
        check(ms.contains("setJFloatType"), "declares setJFloatType");
        check(ms.contains("setJIntType"), "declares setJIntType");
        check(ms.contains("setJLongType"), "declares setJLongType");
        check(ms.contains("setJShortType"), "declares setJShortType");
        check(ms.contains("vtblForType"), "declares vtblForType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("jbooleanType"), "declares field jbooleanType");
        check(fs.contains("jbyteType"), "declares field jbyteType");
        check(fs.contains("jcharType"), "declares field jcharType");
        check(fs.contains("jdoubleType"), "declares field jdoubleType");
        check(fs.contains("jfloatType"), "declares field jfloatType");
        check(fs.contains("jintType"), "declares field jintType");
        check(fs.contains("jlongType"), "declares field jlongType");
        check(fs.contains("jshortType"), "declares field jshortType");
        check(fs.contains("machDesc"), "declares field machDesc");
        check(fs.contains("nameToIntConstantMap"), "declares field nameToIntConstantMap");
        check(fs.contains("nameToLongConstantMap"), "declares field nameToLongConstantMap");
        check(fs.contains("nameToTypeMap"), "declares field nameToTypeMap");
        check(fs.contains("typeToVtbl"), "declares field typeToVtbl");
        check(fs.contains("vtblAccess"), "declares field vtblAccess");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.MachineDescription", "sun.jvm.hotspot.types.basic.VtblAccess"), "declares ctor(sun.jvm.hotspot.debugger.MachineDescription,sun.jvm.hotspot.types.basic.VtblAccess)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
