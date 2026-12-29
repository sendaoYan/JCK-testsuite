/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeEnums conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50TypeEnumsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50TypeEnumsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeEnums");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeEnums"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CALLCONV_FAR_C"), "declares field CALLCONV_FAR_C");
        check(fs.contains("CALLCONV_FAR_FASTCALL"), "declares field CALLCONV_FAR_FASTCALL");
        check(fs.contains("CALLCONV_FAR_PASCAL"), "declares field CALLCONV_FAR_PASCAL");
        check(fs.contains("CALLCONV_FAR_STDCALL"), "declares field CALLCONV_FAR_STDCALL");
        check(fs.contains("CALLCONV_FAR_SYSCALL"), "declares field CALLCONV_FAR_SYSCALL");
        check(fs.contains("CALLCONV_GENERIC"), "declares field CALLCONV_GENERIC");
        check(fs.contains("CALLCONV_MIPS_CALL"), "declares field CALLCONV_MIPS_CALL");
        check(fs.contains("CALLCONV_NEAR_C"), "declares field CALLCONV_NEAR_C");
        check(fs.contains("CALLCONV_NEAR_FASTCALL"), "declares field CALLCONV_NEAR_FASTCALL");
        check(fs.contains("CALLCONV_NEAR_PASCAL"), "declares field CALLCONV_NEAR_PASCAL");
        check(fs.contains("CALLCONV_NEAR_STDCALL"), "declares field CALLCONV_NEAR_STDCALL");
        check(fs.contains("CALLCONV_NEAR_SYSCALL"), "declares field CALLCONV_NEAR_SYSCALL");
        check(fs.contains("CALLCONV_RESERVED"), "declares field CALLCONV_RESERVED");
        check(fs.contains("CALLCONV_THIS_CALL"), "declares field CALLCONV_THIS_CALL");
        check(fs.contains("LABEL_ADDR_MODE_FAR"), "declares field LABEL_ADDR_MODE_FAR");
        check(fs.contains("LABEL_ADDR_MODE_NEAR"), "declares field LABEL_ADDR_MODE_NEAR");
        check(fs.contains("MODIFIER_CONST_MASK"), "declares field MODIFIER_CONST_MASK");
        check(fs.contains("MODIFIER_UNALIGNED_MASK"), "declares field MODIFIER_UNALIGNED_MASK");
        check(fs.contains("MODIFIER_VOLATILE_MASK"), "declares field MODIFIER_VOLATILE_MASK");
        check(fs.contains("POINTER_CONST_MASK"), "declares field POINTER_CONST_MASK");
        check(fs.contains("POINTER_ISFLAT32_MASK"), "declares field POINTER_ISFLAT32_MASK");
        check(fs.contains("POINTER_PTRMODE_MASK"), "declares field POINTER_PTRMODE_MASK");
        check(fs.contains("POINTER_PTRMODE_POINTER"), "declares field POINTER_PTRMODE_POINTER");
        check(fs.contains("POINTER_PTRMODE_PTR_TO_DATA_MEMBER"), "declares field POINTER_PTRMODE_PTR_TO_DATA_MEMBER");
        check(fs.contains("POINTER_PTRMODE_PTR_TO_METHOD"), "declares field POINTER_PTRMODE_PTR_TO_METHOD");
        check(fs.contains("POINTER_PTRMODE_REFERENCE"), "declares field POINTER_PTRMODE_REFERENCE");
        check(fs.contains("POINTER_PTRMODE_SHIFT"), "declares field POINTER_PTRMODE_SHIFT");
        check(fs.contains("POINTER_PTRTYPE_64_BIT"), "declares field POINTER_PTRTYPE_64_BIT");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_ADDRESS_OF_SYMBOL"), "declares field POINTER_PTRTYPE_BASED_ON_ADDRESS_OF_SYMBOL");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_SEGMENT"), "declares field POINTER_PTRTYPE_BASED_ON_SEGMENT");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_SEGMENT_OF_SYMBOL_ADDRESS"), "declares field POINTER_PTRTYPE_BASED_ON_SEGMENT_OF_SYMBOL_ADDRESS");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_SEGMENT_OF_VALUE"), "declares field POINTER_PTRTYPE_BASED_ON_SEGMENT_OF_VALUE");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_SELF"), "declares field POINTER_PTRTYPE_BASED_ON_SELF");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_TYPE"), "declares field POINTER_PTRTYPE_BASED_ON_TYPE");
        check(fs.contains("POINTER_PTRTYPE_BASED_ON_VALUE"), "declares field POINTER_PTRTYPE_BASED_ON_VALUE");
        check(fs.contains("POINTER_PTRTYPE_FAR"), "declares field POINTER_PTRTYPE_FAR");
        check(fs.contains("POINTER_PTRTYPE_FAR_32_BIT"), "declares field POINTER_PTRTYPE_FAR_32_BIT");
        check(fs.contains("POINTER_PTRTYPE_HUGE"), "declares field POINTER_PTRTYPE_HUGE");
        check(fs.contains("POINTER_PTRTYPE_MASK"), "declares field POINTER_PTRTYPE_MASK");
        check(fs.contains("POINTER_PTRTYPE_NEAR"), "declares field POINTER_PTRTYPE_NEAR");
        check(fs.contains("POINTER_PTRTYPE_NEAR_32_BIT"), "declares field POINTER_PTRTYPE_NEAR_32_BIT");
        check(fs.contains("POINTER_PTRTYPE_SHIFT"), "declares field POINTER_PTRTYPE_SHIFT");
        check(fs.contains("POINTER_RESTRICT_MASK"), "declares field POINTER_RESTRICT_MASK");
        check(fs.contains("POINTER_UNALIGNED_MASK"), "declares field POINTER_UNALIGNED_MASK");
        check(fs.contains("POINTER_VOLATILE_MASK"), "declares field POINTER_VOLATILE_MASK");
        check(fs.contains("PROPERTY_CNESTED"), "declares field PROPERTY_CNESTED");
        check(fs.contains("PROPERTY_CTOR"), "declares field PROPERTY_CTOR");
        check(fs.contains("PROPERTY_FWDREF"), "declares field PROPERTY_FWDREF");
        check(fs.contains("PROPERTY_ISNESTED"), "declares field PROPERTY_ISNESTED");
        check(fs.contains("PROPERTY_OPASSIGN"), "declares field PROPERTY_OPASSIGN");
        check(fs.contains("PROPERTY_OPCAST"), "declares field PROPERTY_OPCAST");
        check(fs.contains("PROPERTY_OVEROPS"), "declares field PROPERTY_OVEROPS");
        check(fs.contains("PROPERTY_PACKED"), "declares field PROPERTY_PACKED");
        check(fs.contains("PROPERTY_SCOPED"), "declares field PROPERTY_SCOPED");
        check(fs.contains("PTR_FORMAT_DATA_NVF_NVB"), "declares field PTR_FORMAT_DATA_NVF_NVB");
        check(fs.contains("PTR_FORMAT_DATA_VB"), "declares field PTR_FORMAT_DATA_VB");
        check(fs.contains("PTR_FORMAT_METHOD_NVB_MAP"), "declares field PTR_FORMAT_METHOD_NVB_MAP");
        check(fs.contains("PTR_FORMAT_METHOD_NVB_SAP"), "declares field PTR_FORMAT_METHOD_NVB_SAP");
        check(fs.contains("PTR_FORMAT_METHOD_VB"), "declares field PTR_FORMAT_METHOD_VB");
        check(fs.contains("RESERVED_MODE_DIRECT"), "declares field RESERVED_MODE_DIRECT");
        check(fs.contains("RESERVED_MODE_FAR_32_PTR"), "declares field RESERVED_MODE_FAR_32_PTR");
        check(fs.contains("RESERVED_MODE_FAR_PTR"), "declares field RESERVED_MODE_FAR_PTR");
        check(fs.contains("RESERVED_MODE_HUGE_PTR"), "declares field RESERVED_MODE_HUGE_PTR");
        check(fs.contains("RESERVED_MODE_MASK"), "declares field RESERVED_MODE_MASK");
        check(fs.contains("RESERVED_MODE_NEAR_32_PTR"), "declares field RESERVED_MODE_NEAR_32_PTR");
        check(fs.contains("RESERVED_MODE_NEAR_64_PTR"), "declares field RESERVED_MODE_NEAR_64_PTR");
        check(fs.contains("RESERVED_MODE_NEAR_PTR"), "declares field RESERVED_MODE_NEAR_PTR");
        check(fs.contains("RESERVED_SIZE_INT_1_BYTE"), "declares field RESERVED_SIZE_INT_1_BYTE");
        check(fs.contains("RESERVED_SIZE_INT_2_BYTE"), "declares field RESERVED_SIZE_INT_2_BYTE");
        check(fs.contains("RESERVED_SIZE_INT_4_BYTE"), "declares field RESERVED_SIZE_INT_4_BYTE");
        check(fs.contains("RESERVED_SIZE_INT_8_BYTE"), "declares field RESERVED_SIZE_INT_8_BYTE");
        check(fs.contains("RESERVED_SIZE_MASK"), "declares field RESERVED_SIZE_MASK");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_2_BYTE"), "declares field RESERVED_SIZE_REALLY_INT_2_BYTE");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_2_BYTE_U"), "declares field RESERVED_SIZE_REALLY_INT_2_BYTE_U");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_4_BYTE"), "declares field RESERVED_SIZE_REALLY_INT_4_BYTE");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_4_BYTE_U"), "declares field RESERVED_SIZE_REALLY_INT_4_BYTE_U");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_8_BYTE"), "declares field RESERVED_SIZE_REALLY_INT_8_BYTE");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_8_BYTE_U"), "declares field RESERVED_SIZE_REALLY_INT_8_BYTE_U");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_CHAR"), "declares field RESERVED_SIZE_REALLY_INT_CHAR");
        check(fs.contains("RESERVED_SIZE_REALLY_INT_WCHAR"), "declares field RESERVED_SIZE_REALLY_INT_WCHAR");
        check(fs.contains("RESERVED_SIZE_REAL_128_BIT"), "declares field RESERVED_SIZE_REAL_128_BIT");
        check(fs.contains("RESERVED_SIZE_REAL_32_BIT"), "declares field RESERVED_SIZE_REAL_32_BIT");
        check(fs.contains("RESERVED_SIZE_REAL_48_BIT"), "declares field RESERVED_SIZE_REAL_48_BIT");
        check(fs.contains("RESERVED_SIZE_REAL_64_BIT"), "declares field RESERVED_SIZE_REAL_64_BIT");
        check(fs.contains("RESERVED_SIZE_REAL_80_BIT"), "declares field RESERVED_SIZE_REAL_80_BIT");
        check(fs.contains("RESERVED_SIZE_SPECIAL2_BIT"), "declares field RESERVED_SIZE_SPECIAL2_BIT");
        check(fs.contains("RESERVED_SIZE_SPECIAL2_PASCAL_CHAR"), "declares field RESERVED_SIZE_SPECIAL2_PASCAL_CHAR");
        check(fs.contains("RESERVED_SIZE_SPECIAL_ABSOLUTE_SYMBOL"), "declares field RESERVED_SIZE_SPECIAL_ABSOLUTE_SYMBOL");
        check(fs.contains("RESERVED_SIZE_SPECIAL_BASIC_8_BYTE"), "declares field RESERVED_SIZE_SPECIAL_BASIC_8_BYTE");
        check(fs.contains("RESERVED_SIZE_SPECIAL_FAR_BASIC_STRING"), "declares field RESERVED_SIZE_SPECIAL_FAR_BASIC_STRING");
        check(fs.contains("RESERVED_SIZE_SPECIAL_NEAR_BASIC_STRING"), "declares field RESERVED_SIZE_SPECIAL_NEAR_BASIC_STRING");
        check(fs.contains("RESERVED_SIZE_SPECIAL_NO_TYPE"), "declares field RESERVED_SIZE_SPECIAL_NO_TYPE");
        check(fs.contains("RESERVED_SIZE_SPECIAL_SEGMENT"), "declares field RESERVED_SIZE_SPECIAL_SEGMENT");
        check(fs.contains("RESERVED_SIZE_SPECIAL_UNTRANSLATED"), "declares field RESERVED_SIZE_SPECIAL_UNTRANSLATED");
        check(fs.contains("RESERVED_SIZE_SPECIAL_VOID"), "declares field RESERVED_SIZE_SPECIAL_VOID");
        check(fs.contains("RESERVED_TYPE_BOOLEAN"), "declares field RESERVED_TYPE_BOOLEAN");
        check(fs.contains("RESERVED_TYPE_COMPLEX"), "declares field RESERVED_TYPE_COMPLEX");
        check(fs.contains("RESERVED_TYPE_MASK"), "declares field RESERVED_TYPE_MASK");
        check(fs.contains("RESERVED_TYPE_REAL"), "declares field RESERVED_TYPE_REAL");
        check(fs.contains("RESERVED_TYPE_REALLY_INT"), "declares field RESERVED_TYPE_REALLY_INT");
        check(fs.contains("RESERVED_TYPE_SIGNED_INT"), "declares field RESERVED_TYPE_SIGNED_INT");
        check(fs.contains("RESERVED_TYPE_SPECIAL"), "declares field RESERVED_TYPE_SPECIAL");
        check(fs.contains("RESERVED_TYPE_SPECIAL2"), "declares field RESERVED_TYPE_SPECIAL2");
        check(fs.contains("RESERVED_TYPE_UNSIGNED_INT"), "declares field RESERVED_TYPE_UNSIGNED_INT");
        check(fs.contains("VTENTRY_ADDRESS_PT_DISP"), "declares field VTENTRY_ADDRESS_PT_DISP");
        check(fs.contains("VTENTRY_FAR"), "declares field VTENTRY_FAR");
        check(fs.contains("VTENTRY_FAR_32"), "declares field VTENTRY_FAR_32");
        check(fs.contains("VTENTRY_FAR_PTR_TO_METACLASS"), "declares field VTENTRY_FAR_PTR_TO_METACLASS");
        check(fs.contains("VTENTRY_NEAR"), "declares field VTENTRY_NEAR");
        check(fs.contains("VTENTRY_NEAR_32"), "declares field VTENTRY_NEAR_32");
        check(fs.contains("VTENTRY_THIN"), "declares field VTENTRY_THIN");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
