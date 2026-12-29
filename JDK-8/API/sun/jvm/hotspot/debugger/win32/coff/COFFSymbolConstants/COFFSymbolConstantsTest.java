/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.COFFSymbolConstants conformance: hierarchy and declared members via reflection.
 * @run main COFFSymbolConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class COFFSymbolConstantsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.COFFSymbolConstants");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.COFFSymbolConstants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_SYM_ABSOLUTE"), "declares field IMAGE_SYM_ABSOLUTE");
        check(fs.contains("IMAGE_SYM_CLASS_ARGUMENT"), "declares field IMAGE_SYM_CLASS_ARGUMENT");
        check(fs.contains("IMAGE_SYM_CLASS_AUTOMATIC"), "declares field IMAGE_SYM_CLASS_AUTOMATIC");
        check(fs.contains("IMAGE_SYM_CLASS_BIT_FIELD"), "declares field IMAGE_SYM_CLASS_BIT_FIELD");
        check(fs.contains("IMAGE_SYM_CLASS_BLOCK"), "declares field IMAGE_SYM_CLASS_BLOCK");
        check(fs.contains("IMAGE_SYM_CLASS_END_OF_FUNCTION"), "declares field IMAGE_SYM_CLASS_END_OF_FUNCTION");
        check(fs.contains("IMAGE_SYM_CLASS_END_OF_STRUCT"), "declares field IMAGE_SYM_CLASS_END_OF_STRUCT");
        check(fs.contains("IMAGE_SYM_CLASS_ENUM_TAG"), "declares field IMAGE_SYM_CLASS_ENUM_TAG");
        check(fs.contains("IMAGE_SYM_CLASS_EXTERNAL"), "declares field IMAGE_SYM_CLASS_EXTERNAL");
        check(fs.contains("IMAGE_SYM_CLASS_EXTERNAL_DEF"), "declares field IMAGE_SYM_CLASS_EXTERNAL_DEF");
        check(fs.contains("IMAGE_SYM_CLASS_FILE"), "declares field IMAGE_SYM_CLASS_FILE");
        check(fs.contains("IMAGE_SYM_CLASS_FUNCTION"), "declares field IMAGE_SYM_CLASS_FUNCTION");
        check(fs.contains("IMAGE_SYM_CLASS_LABEL"), "declares field IMAGE_SYM_CLASS_LABEL");
        check(fs.contains("IMAGE_SYM_CLASS_MEMBER_OF_ENUM"), "declares field IMAGE_SYM_CLASS_MEMBER_OF_ENUM");
        check(fs.contains("IMAGE_SYM_CLASS_MEMBER_OF_STRUCT"), "declares field IMAGE_SYM_CLASS_MEMBER_OF_STRUCT");
        check(fs.contains("IMAGE_SYM_CLASS_MEMBER_OF_UNION"), "declares field IMAGE_SYM_CLASS_MEMBER_OF_UNION");
        check(fs.contains("IMAGE_SYM_CLASS_NULL"), "declares field IMAGE_SYM_CLASS_NULL");
        check(fs.contains("IMAGE_SYM_CLASS_REGISTER"), "declares field IMAGE_SYM_CLASS_REGISTER");
        check(fs.contains("IMAGE_SYM_CLASS_REGISTER_PARAM"), "declares field IMAGE_SYM_CLASS_REGISTER_PARAM");
        check(fs.contains("IMAGE_SYM_CLASS_SECTION"), "declares field IMAGE_SYM_CLASS_SECTION");
        check(fs.contains("IMAGE_SYM_CLASS_STATIC"), "declares field IMAGE_SYM_CLASS_STATIC");
        check(fs.contains("IMAGE_SYM_CLASS_STRUCT_TAG"), "declares field IMAGE_SYM_CLASS_STRUCT_TAG");
        check(fs.contains("IMAGE_SYM_CLASS_TYPE_DEFINITION"), "declares field IMAGE_SYM_CLASS_TYPE_DEFINITION");
        check(fs.contains("IMAGE_SYM_CLASS_UNDEFINED_LABEL"), "declares field IMAGE_SYM_CLASS_UNDEFINED_LABEL");
        check(fs.contains("IMAGE_SYM_CLASS_UNDEFINED_STATIC"), "declares field IMAGE_SYM_CLASS_UNDEFINED_STATIC");
        check(fs.contains("IMAGE_SYM_CLASS_UNION_TAG"), "declares field IMAGE_SYM_CLASS_UNION_TAG");
        check(fs.contains("IMAGE_SYM_CLASS_WEAK_EXTERNAL"), "declares field IMAGE_SYM_CLASS_WEAK_EXTERNAL");
        check(fs.contains("IMAGE_SYM_DEBUG"), "declares field IMAGE_SYM_DEBUG");
        check(fs.contains("IMAGE_SYM_DTYPE_ARRAY"), "declares field IMAGE_SYM_DTYPE_ARRAY");
        check(fs.contains("IMAGE_SYM_DTYPE_FUNCTION"), "declares field IMAGE_SYM_DTYPE_FUNCTION");
        check(fs.contains("IMAGE_SYM_DTYPE_NULL"), "declares field IMAGE_SYM_DTYPE_NULL");
        check(fs.contains("IMAGE_SYM_DTYPE_POINTER"), "declares field IMAGE_SYM_DTYPE_POINTER");
        check(fs.contains("IMAGE_SYM_TYPE_BYTE"), "declares field IMAGE_SYM_TYPE_BYTE");
        check(fs.contains("IMAGE_SYM_TYPE_CHAR"), "declares field IMAGE_SYM_TYPE_CHAR");
        check(fs.contains("IMAGE_SYM_TYPE_DOUBLE"), "declares field IMAGE_SYM_TYPE_DOUBLE");
        check(fs.contains("IMAGE_SYM_TYPE_DWORD"), "declares field IMAGE_SYM_TYPE_DWORD");
        check(fs.contains("IMAGE_SYM_TYPE_ENUM"), "declares field IMAGE_SYM_TYPE_ENUM");
        check(fs.contains("IMAGE_SYM_TYPE_FLOAT"), "declares field IMAGE_SYM_TYPE_FLOAT");
        check(fs.contains("IMAGE_SYM_TYPE_INT"), "declares field IMAGE_SYM_TYPE_INT");
        check(fs.contains("IMAGE_SYM_TYPE_LONG"), "declares field IMAGE_SYM_TYPE_LONG");
        check(fs.contains("IMAGE_SYM_TYPE_MOE"), "declares field IMAGE_SYM_TYPE_MOE");
        check(fs.contains("IMAGE_SYM_TYPE_NULL"), "declares field IMAGE_SYM_TYPE_NULL");
        check(fs.contains("IMAGE_SYM_TYPE_SHORT"), "declares field IMAGE_SYM_TYPE_SHORT");
        check(fs.contains("IMAGE_SYM_TYPE_STRUCT"), "declares field IMAGE_SYM_TYPE_STRUCT");
        check(fs.contains("IMAGE_SYM_TYPE_UINT"), "declares field IMAGE_SYM_TYPE_UINT");
        check(fs.contains("IMAGE_SYM_TYPE_UNION"), "declares field IMAGE_SYM_TYPE_UNION");
        check(fs.contains("IMAGE_SYM_TYPE_VOID"), "declares field IMAGE_SYM_TYPE_VOID");
        check(fs.contains("IMAGE_SYM_TYPE_WORD"), "declares field IMAGE_SYM_TYPE_WORD");
        check(fs.contains("IMAGE_SYM_UNDEFINED"), "declares field IMAGE_SYM_UNDEFINED");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
