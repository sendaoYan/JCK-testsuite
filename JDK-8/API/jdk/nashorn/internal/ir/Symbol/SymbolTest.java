/*
 * @test
 * @summary jdk.nashorn.internal.ir.Symbol conformance: hierarchy and declared members via reflection.
 * @run main SymbolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SymbolTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.Symbol");
        check(c.getName().equals("jdk.nashorn.internal.ir.Symbol"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        check(in.contains("java.lang.Cloneable"), "implements java.lang.Cloneable");
        check(in.contains("java.lang.Comparable"), "implements java.lang.Comparable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("align"), "declares align");
        check(ms.contains("clearFlag"), "declares clearFlag");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("compareTo"), "declares compareTo");
        check(ms.contains("getFieldIndex"), "declares getFieldIndex");
        check(ms.contains("getFirstSlot"), "declares getFirstSlot");
        check(ms.contains("getFlags"), "declares getFlags");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getSlot"), "declares getSlot");
        check(ms.contains("getUseCount"), "declares getUseCount");
        check(ms.contains("hasBeenDeclared"), "declares hasBeenDeclared");
        check(ms.contains("hasSlot"), "declares hasSlot");
        check(ms.contains("hasSlotFor"), "declares hasSlotFor");
        check(ms.contains("increaseUseCount"), "declares increaseUseCount");
        check(ms.contains("isBlockScoped"), "declares isBlockScoped");
        check(ms.contains("isBytecodeLocal"), "declares isBytecodeLocal");
        check(ms.contains("isConst"), "declares isConst");
        check(ms.contains("isDead"), "declares isDead");
        check(ms.contains("isFunctionDeclaration"), "declares isFunctionDeclaration");
        check(ms.contains("isFunctionSelf"), "declares isFunctionSelf");
        check(ms.contains("isGlobal"), "declares isGlobal");
        check(ms.contains("isInternal"), "declares isInternal");
        check(ms.contains("isLet"), "declares isLet");
        check(ms.contains("isParam"), "declares isParam");
        check(ms.contains("isProgramLevel"), "declares isProgramLevel");
        check(ms.contains("isScope"), "declares isScope");
        check(ms.contains("isSlotted"), "declares isSlotted");
        check(ms.contains("isThis"), "declares isThis");
        check(ms.contains("isVar"), "declares isVar");
        check(ms.contains("less"), "declares less");
        check(ms.contains("print"), "declares print");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("setFieldIndex"), "declares setFieldIndex");
        check(ms.contains("setFirstSlot"), "declares setFirstSlot");
        check(ms.contains("setFlag"), "declares setFlag");
        check(ms.contains("setFlags"), "declares setFlags");
        check(ms.contains("setHasBeenDeclared"), "declares setHasBeenDeclared");
        check(ms.contains("setHasSlotFor"), "declares setHasSlotFor");
        check(ms.contains("setIsFunctionDeclaration"), "declares setIsFunctionDeclaration");
        check(ms.contains("setIsScope"), "declares setIsScope");
        check(ms.contains("setNeedsSlot"), "declares setNeedsSlot");
        check(ms.contains("setSymbolIsScope"), "declares setSymbolIsScope");
        check(ms.contains("shouldTrace"), "declares shouldTrace");
        check(ms.contains("slotCount"), "declares slotCount");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("trace"), "declares trace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("HAS_BEEN_DECLARED"), "declares field HAS_BEEN_DECLARED");
        check(fs.contains("HAS_DOUBLE_VALUE"), "declares field HAS_DOUBLE_VALUE");
        check(fs.contains("HAS_INT_VALUE"), "declares field HAS_INT_VALUE");
        check(fs.contains("HAS_OBJECT_VALUE"), "declares field HAS_OBJECT_VALUE");
        check(fs.contains("HAS_SLOT"), "declares field HAS_SLOT");
        check(fs.contains("IS_CONST"), "declares field IS_CONST");
        check(fs.contains("IS_FUNCTION_DECLARATION"), "declares field IS_FUNCTION_DECLARATION");
        check(fs.contains("IS_FUNCTION_SELF"), "declares field IS_FUNCTION_SELF");
        check(fs.contains("IS_GLOBAL"), "declares field IS_GLOBAL");
        check(fs.contains("IS_INTERNAL"), "declares field IS_INTERNAL");
        check(fs.contains("IS_LET"), "declares field IS_LET");
        check(fs.contains("IS_PARAM"), "declares field IS_PARAM");
        check(fs.contains("IS_PROGRAM_LEVEL"), "declares field IS_PROGRAM_LEVEL");
        check(fs.contains("IS_SCOPE"), "declares field IS_SCOPE");
        check(fs.contains("IS_THIS"), "declares field IS_THIS");
        check(fs.contains("IS_VAR"), "declares field IS_VAR");
        check(fs.contains("KINDMASK"), "declares field KINDMASK");
        check(fs.contains("TRACE_SYMBOLS"), "declares field TRACE_SYMBOLS");
        check(fs.contains("TRACE_SYMBOLS_STACKTRACE"), "declares field TRACE_SYMBOLS_STACKTRACE");
        check(fs.contains("fieldIndex"), "declares field fieldIndex");
        check(fs.contains("firstSlot"), "declares field firstSlot");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("useCount"), "declares field useCount");
        check(hasCtor(c, "java.lang.String", "int"), "declares ctor(java.lang.String,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
