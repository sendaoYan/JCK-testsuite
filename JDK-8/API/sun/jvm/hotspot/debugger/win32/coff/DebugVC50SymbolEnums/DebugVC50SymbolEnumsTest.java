/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolEnums conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50SymbolEnumsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50SymbolEnumsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolEnums");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50SymbolEnums"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("COMPFLAG_AMBIENT_CODE_MASK"), "declares field COMPFLAG_AMBIENT_CODE_MASK");
        check(fs.contains("COMPFLAG_AMBIENT_CODE_SHIFT"), "declares field COMPFLAG_AMBIENT_CODE_SHIFT");
        check(fs.contains("COMPFLAG_AMBIENT_DATA_MASK"), "declares field COMPFLAG_AMBIENT_DATA_MASK");
        check(fs.contains("COMPFLAG_AMBIENT_DATA_SHIFT"), "declares field COMPFLAG_AMBIENT_DATA_SHIFT");
        check(fs.contains("COMPFLAG_AMBIENT_MODEL_FAR"), "declares field COMPFLAG_AMBIENT_MODEL_FAR");
        check(fs.contains("COMPFLAG_AMBIENT_MODEL_HUGE"), "declares field COMPFLAG_AMBIENT_MODEL_HUGE");
        check(fs.contains("COMPFLAG_AMBIENT_MODEL_NEAR"), "declares field COMPFLAG_AMBIENT_MODEL_NEAR");
        check(fs.contains("COMPFLAG_FLOAT_PACKAGE_ALTMATH"), "declares field COMPFLAG_FLOAT_PACKAGE_ALTMATH");
        check(fs.contains("COMPFLAG_FLOAT_PACKAGE_EMULATOR"), "declares field COMPFLAG_FLOAT_PACKAGE_EMULATOR");
        check(fs.contains("COMPFLAG_FLOAT_PACKAGE_HARDWARE"), "declares field COMPFLAG_FLOAT_PACKAGE_HARDWARE");
        check(fs.contains("COMPFLAG_FLOAT_PACKAGE_MASK"), "declares field COMPFLAG_FLOAT_PACKAGE_MASK");
        check(fs.contains("COMPFLAG_FLOAT_PACKAGE_SHIFT"), "declares field COMPFLAG_FLOAT_PACKAGE_SHIFT");
        check(fs.contains("COMPFLAG_FLOAT_PRECISION_ANSI_C"), "declares field COMPFLAG_FLOAT_PRECISION_ANSI_C");
        check(fs.contains("COMPFLAG_FLOAT_PRECISION_MASK"), "declares field COMPFLAG_FLOAT_PRECISION_MASK");
        check(fs.contains("COMPFLAG_FLOAT_PRECISION_SHIFT"), "declares field COMPFLAG_FLOAT_PRECISION_SHIFT");
        check(fs.contains("COMPFLAG_LANGUAGE_BASIC"), "declares field COMPFLAG_LANGUAGE_BASIC");
        check(fs.contains("COMPFLAG_LANGUAGE_C"), "declares field COMPFLAG_LANGUAGE_C");
        check(fs.contains("COMPFLAG_LANGUAGE_COBOL"), "declares field COMPFLAG_LANGUAGE_COBOL");
        check(fs.contains("COMPFLAG_LANGUAGE_CPP"), "declares field COMPFLAG_LANGUAGE_CPP");
        check(fs.contains("COMPFLAG_LANGUAGE_FORTRAN"), "declares field COMPFLAG_LANGUAGE_FORTRAN");
        check(fs.contains("COMPFLAG_LANGUAGE_MASK"), "declares field COMPFLAG_LANGUAGE_MASK");
        check(fs.contains("COMPFLAG_LANGUAGE_MASM"), "declares field COMPFLAG_LANGUAGE_MASM");
        check(fs.contains("COMPFLAG_LANGUAGE_PASCAL"), "declares field COMPFLAG_LANGUAGE_PASCAL");
        check(fs.contains("COMPFLAG_LANGUAGE_SHIFT"), "declares field COMPFLAG_LANGUAGE_SHIFT");
        check(fs.contains("COMPFLAG_MODE32_MASK"), "declares field COMPFLAG_MODE32_MASK");
        check(fs.contains("COMPFLAG_PCODE_PRESENT_MASK"), "declares field COMPFLAG_PCODE_PRESENT_MASK");
        check(fs.contains("EXMODEL_CODE"), "declares field EXMODEL_CODE");
        check(fs.contains("EXMODEL_JUMP_TABLE"), "declares field EXMODEL_JUMP_TABLE");
        check(fs.contains("EXMODEL_MICROFOCUS_COBOL"), "declares field EXMODEL_MICROFOCUS_COBOL");
        check(fs.contains("EXMODEL_NATIVE"), "declares field EXMODEL_NATIVE");
        check(fs.contains("EXMODEL_NOT_CODE"), "declares field EXMODEL_NOT_CODE");
        check(fs.contains("EXMODEL_PADDING"), "declares field EXMODEL_PADDING");
        check(fs.contains("EXMODEL_PADDING_FOR_ALIGNMENT"), "declares field EXMODEL_PADDING_FOR_ALIGNMENT");
        check(fs.contains("EXMODEL_PCODE"), "declares field EXMODEL_PCODE");
        check(fs.contains("FUNCRET_INDIRECT_CALLER_FAR"), "declares field FUNCRET_INDIRECT_CALLER_FAR");
        check(fs.contains("FUNCRET_INDIRECT_CALLER_NEAR"), "declares field FUNCRET_INDIRECT_CALLER_NEAR");
        check(fs.contains("FUNCRET_INDIRECT_RETURNEE_FAR"), "declares field FUNCRET_INDIRECT_RETURNEE_FAR");
        check(fs.contains("FUNCRET_INDIRECT_RETURNEE_NEAR"), "declares field FUNCRET_INDIRECT_RETURNEE_NEAR");
        check(fs.contains("FUNCRET_IN_REGISTERS"), "declares field FUNCRET_IN_REGISTERS");
        check(fs.contains("FUNCRET_RETURNEE_STACK_CLEANUP_MASK"), "declares field FUNCRET_RETURNEE_STACK_CLEANUP_MASK");
        check(fs.contains("FUNCRET_VARARGS_LEFT_TO_RIGHT_MASK"), "declares field FUNCRET_VARARGS_LEFT_TO_RIGHT_MASK");
        check(fs.contains("FUNCRET_VOID"), "declares field FUNCRET_VOID");
        check(fs.contains("MACHTYPE_ALPHA"), "declares field MACHTYPE_ALPHA");
        check(fs.contains("MACHTYPE_INTEL_80286"), "declares field MACHTYPE_INTEL_80286");
        check(fs.contains("MACHTYPE_INTEL_80386"), "declares field MACHTYPE_INTEL_80386");
        check(fs.contains("MACHTYPE_INTEL_80486"), "declares field MACHTYPE_INTEL_80486");
        check(fs.contains("MACHTYPE_INTEL_8080"), "declares field MACHTYPE_INTEL_8080");
        check(fs.contains("MACHTYPE_INTEL_8086"), "declares field MACHTYPE_INTEL_8086");
        check(fs.contains("MACHTYPE_INTEL_PENTIUM"), "declares field MACHTYPE_INTEL_PENTIUM");
        check(fs.contains("MACHTYPE_INTEL_PENTIUM_PRO"), "declares field MACHTYPE_INTEL_PENTIUM_PRO");
        check(fs.contains("MACHTYPE_MC68000"), "declares field MACHTYPE_MC68000");
        check(fs.contains("MACHTYPE_MC68010"), "declares field MACHTYPE_MC68010");
        check(fs.contains("MACHTYPE_MC68020"), "declares field MACHTYPE_MC68020");
        check(fs.contains("MACHTYPE_MC68030"), "declares field MACHTYPE_MC68030");
        check(fs.contains("MACHTYPE_MC68040"), "declares field MACHTYPE_MC68040");
        check(fs.contains("MACHTYPE_MIPS_R4000"), "declares field MACHTYPE_MIPS_R4000");
        check(fs.contains("MACHTYPE_MIPS_RESERVED"), "declares field MACHTYPE_MIPS_RESERVED");
        check(fs.contains("MACHTYPE_MIPS_RESERVED2"), "declares field MACHTYPE_MIPS_RESERVED2");
        check(fs.contains("MACHTYPE_PPC601"), "declares field MACHTYPE_PPC601");
        check(fs.contains("MACHTYPE_PPC603"), "declares field MACHTYPE_PPC603");
        check(fs.contains("MACHTYPE_PPC604"), "declares field MACHTYPE_PPC604");
        check(fs.contains("MACHTYPE_PPC620"), "declares field MACHTYPE_PPC620");
        check(fs.contains("PROCFLAGS_FAR_RETURN"), "declares field PROCFLAGS_FAR_RETURN");
        check(fs.contains("PROCFLAGS_FRAME_POINTER_OMITTED"), "declares field PROCFLAGS_FRAME_POINTER_OMITTED");
        check(fs.contains("PROCFLAGS_INTERRUPT_ROUTINE"), "declares field PROCFLAGS_INTERRUPT_ROUTINE");
        check(fs.contains("PROCFLAGS_NEVER_RETURN"), "declares field PROCFLAGS_NEVER_RETURN");
        check(fs.contains("THUNK_ADJUSTOR"), "declares field THUNK_ADJUSTOR");
        check(fs.contains("THUNK_NO_TYPE"), "declares field THUNK_NO_TYPE");
        check(fs.contains("THUNK_PCODE"), "declares field THUNK_PCODE");
        check(fs.contains("THUNK_VCALL"), "declares field THUNK_VCALL");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
