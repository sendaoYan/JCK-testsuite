/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeLeafIndices conformance: hierarchy and declared members via reflection.
 * @run main DebugVC50TypeLeafIndicesTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebugVC50TypeLeafIndicesTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeLeafIndices");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.DebugVC50TypeLeafIndices"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("LF_ARGLIST"), "declares field LF_ARGLIST");
        check(fs.contains("LF_ARRAY"), "declares field LF_ARRAY");
        check(fs.contains("LF_BARRAY"), "declares field LF_BARRAY");
        check(fs.contains("LF_BCLASS"), "declares field LF_BCLASS");
        check(fs.contains("LF_BITFIELD"), "declares field LF_BITFIELD");
        check(fs.contains("LF_CHAR"), "declares field LF_CHAR");
        check(fs.contains("LF_CLASS"), "declares field LF_CLASS");
        check(fs.contains("LF_COBOL0"), "declares field LF_COBOL0");
        check(fs.contains("LF_COBOL1"), "declares field LF_COBOL1");
        check(fs.contains("LF_COMPLEX128"), "declares field LF_COMPLEX128");
        check(fs.contains("LF_COMPLEX32"), "declares field LF_COMPLEX32");
        check(fs.contains("LF_COMPLEX64"), "declares field LF_COMPLEX64");
        check(fs.contains("LF_COMPLEX80"), "declares field LF_COMPLEX80");
        check(fs.contains("LF_DEFARG"), "declares field LF_DEFARG");
        check(fs.contains("LF_DERIVED"), "declares field LF_DERIVED");
        check(fs.contains("LF_DIMARRAY"), "declares field LF_DIMARRAY");
        check(fs.contains("LF_DIMCONLU"), "declares field LF_DIMCONLU");
        check(fs.contains("LF_DIMCONU"), "declares field LF_DIMCONU");
        check(fs.contains("LF_DIMVARLU"), "declares field LF_DIMVARLU");
        check(fs.contains("LF_DIMVARU"), "declares field LF_DIMVARU");
        check(fs.contains("LF_ENDPRECOMP"), "declares field LF_ENDPRECOMP");
        check(fs.contains("LF_ENUM"), "declares field LF_ENUM");
        check(fs.contains("LF_ENUMERATE"), "declares field LF_ENUMERATE");
        check(fs.contains("LF_FIELDLIST"), "declares field LF_FIELDLIST");
        check(fs.contains("LF_FRIENDCLS"), "declares field LF_FRIENDCLS");
        check(fs.contains("LF_FRIENDFCN"), "declares field LF_FRIENDFCN");
        check(fs.contains("LF_INDEX"), "declares field LF_INDEX");
        check(fs.contains("LF_IVBCLASS"), "declares field LF_IVBCLASS");
        check(fs.contains("LF_LABEL"), "declares field LF_LABEL");
        check(fs.contains("LF_LONG"), "declares field LF_LONG");
        check(fs.contains("LF_MEMBER"), "declares field LF_MEMBER");
        check(fs.contains("LF_MEMBERMODIFY"), "declares field LF_MEMBERMODIFY");
        check(fs.contains("LF_METHOD"), "declares field LF_METHOD");
        check(fs.contains("LF_METHODLIST"), "declares field LF_METHODLIST");
        check(fs.contains("LF_MFUNCTION"), "declares field LF_MFUNCTION");
        check(fs.contains("LF_MODIFIER"), "declares field LF_MODIFIER");
        check(fs.contains("LF_NESTTYPE"), "declares field LF_NESTTYPE");
        check(fs.contains("LF_NESTTYPEEX"), "declares field LF_NESTTYPEEX");
        check(fs.contains("LF_NOTTRAN"), "declares field LF_NOTTRAN");
        check(fs.contains("LF_NULL"), "declares field LF_NULL");
        check(fs.contains("LF_NUMERIC"), "declares field LF_NUMERIC");
        check(fs.contains("LF_OEM"), "declares field LF_OEM");
        check(fs.contains("LF_ONEMETHOD"), "declares field LF_ONEMETHOD");
        check(fs.contains("LF_PAD0"), "declares field LF_PAD0");
        check(fs.contains("LF_PAD1"), "declares field LF_PAD1");
        check(fs.contains("LF_PAD10"), "declares field LF_PAD10");
        check(fs.contains("LF_PAD11"), "declares field LF_PAD11");
        check(fs.contains("LF_PAD12"), "declares field LF_PAD12");
        check(fs.contains("LF_PAD13"), "declares field LF_PAD13");
        check(fs.contains("LF_PAD14"), "declares field LF_PAD14");
        check(fs.contains("LF_PAD15"), "declares field LF_PAD15");
        check(fs.contains("LF_PAD2"), "declares field LF_PAD2");
        check(fs.contains("LF_PAD3"), "declares field LF_PAD3");
        check(fs.contains("LF_PAD4"), "declares field LF_PAD4");
        check(fs.contains("LF_PAD5"), "declares field LF_PAD5");
        check(fs.contains("LF_PAD6"), "declares field LF_PAD6");
        check(fs.contains("LF_PAD7"), "declares field LF_PAD7");
        check(fs.contains("LF_PAD8"), "declares field LF_PAD8");
        check(fs.contains("LF_PAD9"), "declares field LF_PAD9");
        check(fs.contains("LF_POINTER"), "declares field LF_POINTER");
        check(fs.contains("LF_PRECOMP"), "declares field LF_PRECOMP");
        check(fs.contains("LF_PROCEDURE"), "declares field LF_PROCEDURE");
        check(fs.contains("LF_QUADWORD"), "declares field LF_QUADWORD");
        check(fs.contains("LF_REAL128"), "declares field LF_REAL128");
        check(fs.contains("LF_REAL32"), "declares field LF_REAL32");
        check(fs.contains("LF_REAL48"), "declares field LF_REAL48");
        check(fs.contains("LF_REAL64"), "declares field LF_REAL64");
        check(fs.contains("LF_REAL80"), "declares field LF_REAL80");
        check(fs.contains("LF_REFSYM"), "declares field LF_REFSYM");
        check(fs.contains("LF_SHORT"), "declares field LF_SHORT");
        check(fs.contains("LF_SKIP"), "declares field LF_SKIP");
        check(fs.contains("LF_STMEMBER"), "declares field LF_STMEMBER");
        check(fs.contains("LF_STRUCTURE"), "declares field LF_STRUCTURE");
        check(fs.contains("LF_TYPESERVER"), "declares field LF_TYPESERVER");
        check(fs.contains("LF_ULONG"), "declares field LF_ULONG");
        check(fs.contains("LF_UNION"), "declares field LF_UNION");
        check(fs.contains("LF_UQUADWORD"), "declares field LF_UQUADWORD");
        check(fs.contains("LF_USHORT"), "declares field LF_USHORT");
        check(fs.contains("LF_VARSTRING"), "declares field LF_VARSTRING");
        check(fs.contains("LF_VBCLASS"), "declares field LF_VBCLASS");
        check(fs.contains("LF_VFTPATH"), "declares field LF_VFTPATH");
        check(fs.contains("LF_VFUNCOFF"), "declares field LF_VFUNCOFF");
        check(fs.contains("LF_VFUNCTAB"), "declares field LF_VFUNCTAB");
        check(fs.contains("LF_VTSHAPE"), "declares field LF_VTSHAPE");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
