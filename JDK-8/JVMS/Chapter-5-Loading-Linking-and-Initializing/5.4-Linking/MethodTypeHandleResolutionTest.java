/*
 * @test
 * @summary JVMS 5.4.3.5: method type resolution resolves descriptor classes
 *          (a missing class yields NoClassDefFoundError) and yields an equal
 *          MethodType; method handle resolution supports all nine kinds with
 *          the bytecode behaviors of Table 5.4.3.5-A/B; a handle to a
 *          variable-arity method whose last parameter is not an array (or
 *          that has no parameters) throws IncompatibleClassChangeError.
 * @compile MH_Holder.java MH_Iface.java MH_Impl.java
 * @compile ../../Chapter-4-The-class-File-Format/4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main MethodTypeHandleResolutionTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

public class MethodTypeHandleResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(MethodTypeHandleResolutionTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static int[] ldc(int idx) { return new int[] { 0x12, idx, (byte) 0xb0 }; }

    static byte[] buildHandles() {
        ClassFileBuilder b = new ClassFileBuilder("MHGen");
        b.superName("MH_Holder");   // so REF_invokeSpecial to MH_Holder.m is legal
        int fF = b.fieldref("MH_Holder", "f", "I");
        int fSf = b.fieldref("MH_Holder", "sf", "I");
        int mM = b.methodref("MH_Holder", "m", "(I)I");
        int mSm = b.methodref("MH_Holder", "sm", "(I)I");
        int mInit = b.methodref("MH_Holder", "<init>", "(I)V");
        int iIm = b.imethodref("MH_Iface", "im", "(I)I");
        int superInit = b.methodref("MH_Holder", "<init>", "()V");
        b.addMethod(ClassFileBuilder.ACC_PUBLIC, "<init>", "()V")
         .code(1, 1, new int[] { 0x2a, 0xb7, (superInit >> 8) & 0xFF, superInit & 0xFF, 0xb1 });
        b.addMethod(ClassFileBuilder.ACC_PUBLIC, "mm", "(I)I")
         .code(2, 2, new int[] { 0x1b, 0x07, 0x60, 0xac });
        int mMM = b.methodref("MHGen", "mm", "(I)I");
        int[] h = new int[] {
            b.methodHandle(1, fF),
            b.methodHandle(2, fSf),
            b.methodHandle(3, fF),
            b.methodHandle(4, fSf),
            b.methodHandle(5, mM),
            b.methodHandle(6, mSm),
            b.methodHandle(7, mMM),
            b.methodHandle(8, mInit),
            b.methodHandle(9, iIm)
        };
        for (int i = 0; i < h.length; i++) {
            b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                        "h" + (i + 1), "()Ljava/lang/invoke/MethodHandle;")
             .code(1, 0, ldc(h[i]));
        }
        return b.build();
    }

    static byte[] buildMethodTypes() {
        ClassFileBuilder b = new ClassFileBuilder("MTGen");
        int ok = b.methodType("(I)Ljava/lang/Integer;");
        int missing = b.methodType("(LNoSuchTypeXYZ;)V");
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                    "ok", "()Ljava/lang/invoke/MethodType;")
         .code(1, 0, ldc(ok));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                    "missing", "()Ljava/lang/invoke/MethodType;")
         .code(1, 0, ldc(missing));
        return b.build();
    }

    static byte[] buildVarargs() {
        ClassFileBuilder b = new ClassFileBuilder("VarargsGen");
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC
                    | ClassFileBuilder.ACC_VARARGS, "v", "(I)V")
         .code(0, 1, 0xb1);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC
                    | ClassFileBuilder.ACC_VARARGS, "e", "()V")
         .code(0, 0, 0xb1);
        int mV = b.methodref("VarargsGen", "v", "(I)V");
        int mE = b.methodref("VarargsGen", "e", "()V");
        int hV = b.methodHandle(6, mV);
        int hE = b.methodHandle(6, mE);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                    "hV", "()Ljava/lang/invoke/MethodHandle;")
         .code(1, 0, ldc(hV));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                    "hE", "()Ljava/lang/invoke/MethodHandle;")
         .code(1, 0, ldc(hE));
        return b.build();
    }

    public static void main(String[] args) throws Throwable {
        Class<?> mt = new DefLoader().def("MTGen", buildMethodTypes());
        Object ok = mt.getMethod("ok").invoke(null);
        check(MethodType.methodType(Integer.class, int.class).equals(ok),
                "MethodType constant resolves to expected MethodType");
        try {
            mt.getMethod("missing").invoke(null);
            throw new AssertionError("missing descriptor class not rejected");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            check(ite.getCause() instanceof NoClassDefFoundError,
                    "MethodType with missing class -> NoClassDefFoundError, got " + ite.getCause());
        }

        Class<?> mh = new DefLoader().def("MHGen", buildHandles());
        MethodHandle[] hs = new MethodHandle[9];
        for (int i = 0; i < 9; i++) {
            hs[i] = (MethodHandle) mh.getMethod("h" + (i + 1)).invoke(null);
        }
        check(hs[0].type().equals(MethodType.methodType(int.class, MH_Holder.class)),
                "kind 1 type (C)I");
        check(hs[1].type().equals(MethodType.methodType(int.class)), "kind 2 type ()I");
        check(hs[2].type().equals(MethodType.methodType(void.class, MH_Holder.class, int.class)),
                "kind 3 type (C,I)V");
        check(hs[3].type().equals(MethodType.methodType(void.class, int.class)), "kind 4 type (I)V");
        check(hs[4].type().equals(MethodType.methodType(int.class, MH_Holder.class, int.class)),
                "kind 5 type (C,I)I");
        check(hs[5].type().equals(MethodType.methodType(int.class, int.class)), "kind 6 type (I)I");
        check(hs[6].type().equals(MethodType.methodType(int.class, mh, int.class)),
                "kind 7 type (C,I)I with C = MHGen");
        check(hs[7].type().equals(MethodType.methodType(MH_Holder.class, int.class)),
                "kind 8 type (I)C");
        check(hs[8].type().equals(MethodType.methodType(int.class, MH_Iface.class, int.class)),
                "kind 9 type (C,I)I");

        MH_Holder holder = new MH_Holder();
        check((int) hs[0].invokeExact(holder) == 10, "kind 1 getField");
        check((int) hs[1].invokeExact() == 20, "kind 2 getStatic");
        hs[2].invokeExact(holder, 77);
        check(holder.f == 77, "kind 3 putField");
        hs[3].invokeExact(88);
        check(MH_Holder.sf == 88, "kind 4 putStatic");
        check((int) hs[4].invokeExact(holder, 5) == 6, "kind 5 invokeVirtual");
        check((int) hs[5].invokeExact(5) == 7, "kind 6 invokeStatic");
        Object genInst = mh.getDeclaredConstructor().newInstance();
        check(((Integer) hs[6].invoke(genInst, 5)) == 9, "kind 7 invokeSpecial");
        MH_Holder created = (MH_Holder) hs[7].invokeExact(9);
        check(created.f == 9, "kind 8 newInvokeSpecial");
        check((int) hs[8].invokeExact((MH_Iface) new MH_Impl(), 5) == 8, "kind 9 invokeInterface");

        Class<?> vg = new DefLoader().def("VarargsGen", buildVarargs());
        for (String name : new String[] { "hV", "hE" }) {
            try {
                vg.getMethod(name).invoke(null);
                throw new AssertionError(name + ": varargs handle not rejected");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                check(ite.getCause() instanceof IncompatibleClassChangeError,
                        name + ": varargs non-array/empty params -> ICCE, got " + ite.getCause());
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
