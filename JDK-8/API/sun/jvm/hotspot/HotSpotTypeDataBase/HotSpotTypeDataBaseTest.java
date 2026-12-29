/*
 * @test
 * @summary sun.jvm.hotspot.HotSpotTypeDataBase conformance: hierarchy and declared members via reflection.
 * @run main HotSpotTypeDataBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class HotSpotTypeDataBaseTest {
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
        Class<?> c = load("sun.jvm.hotspot.HotSpotTypeDataBase");
        check(c.getName().equals("sun.jvm.hotspot.HotSpotTypeDataBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.types.basic.BasicTypeDataBase"), "superclass sun.jvm.hotspot.types.basic.BasicTypeDataBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("createBasicType"), "declares createBasicType");
        check(ms.contains("createField"), "declares createField");
        check(ms.contains("createType"), "declares createType");
        check(ms.contains("dumpMemory"), "declares dumpMemory");
        check(ms.contains("getLongValueFromProcess"), "declares getLongValueFromProcess");
        check(ms.contains("initializePrimitiveTypes"), "declares initializePrimitiveTypes");
        check(ms.contains("internalCreateField"), "declares internalCreateField");
        check(ms.contains("lookupInProcess"), "declares lookupInProcess");
        check(ms.contains("lookupOrCreateClass"), "declares lookupOrCreateClass");
        check(ms.contains("lookupOrFail"), "declares lookupOrFail");
        check(ms.contains("lookupPrimitiveType"), "declares lookupPrimitiveType");
        check(ms.contains("lookupType"), "declares lookupType");
        check(ms.contains("readExternalDefinitions"), "declares readExternalDefinitions");
        check(ms.contains("readVMIntConstants"), "declares readVMIntConstants");
        check(ms.contains("readVMLongConstants"), "declares readVMLongConstants");
        check(ms.contains("readVMStructs"), "declares readVMStructs");
        check(ms.contains("readVMTypes"), "declares readVMTypes");
        check(ms.contains("recursiveCreateBasicPointerType"), "declares recursiveCreateBasicPointerType");
        check(ms.contains("typeNameIsPointerType"), "declares typeNameIsPointerType");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("C_INT32_SIZE"), "declares field C_INT32_SIZE");
        check(fs.contains("C_INT64_SIZE"), "declares field C_INT64_SIZE");
        check(fs.contains("C_INT8_SIZE"), "declares field C_INT8_SIZE");
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("MAX_DUPLICATE_DEFINITIONS"), "declares field MAX_DUPLICATE_DEFINITIONS");
        check(fs.contains("UNINITIALIZED_SIZE"), "declares field UNINITIALIZED_SIZE");
        check(fs.contains("duplicateDefCount"), "declares field duplicateDefCount");
        check(fs.contains("jvmLibNames"), "declares field jvmLibNames");
        check(fs.contains("pointerSize"), "declares field pointerSize");
        check(fs.contains("symbolLookup"), "declares field symbolLookup");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.MachineDescription", "sun.jvm.hotspot.types.basic.VtblAccess", "sun.jvm.hotspot.debugger.Debugger", "[Ljava.lang.String;"), "declares ctor(sun.jvm.hotspot.debugger.MachineDescription,sun.jvm.hotspot.types.basic.VtblAccess,sun.jvm.hotspot.debugger.Debugger,[Ljava.lang.String;)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
