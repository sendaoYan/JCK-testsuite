/*
 * @test
 * @summary JVMS 4.10.1.9 ldc/ldc_w/ldc2_w: ldc and ldc_w accept only int,
 *          float, String, Class, MethodType and MethodHandle constant pool
 *          entries; ldc2_w accepts only long and double.  A mismatched tag is
 *          rejected with VerifyError.  Valid ldc/ldc_w/ldc2_w constants of
 *          all eight kinds resolve and push the documented types.
 * @compile ClassFileBuilder.java
 * @run main LdcTypeRulesTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

public class LdcTypeRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(LdcTypeRulesTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    static void expectVerifyError(String name, byte[] bytes) {
        try {
            DefLoader l = new DefLoader();
            l.def(name, bytes);
            Class.forName(name, true, l);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    static byte[] badLdc(String name, boolean isLong) {
        ClassFileBuilder b = new ClassFileBuilder(name);
        int idx = isLong ? b.lng(5L) : b.dbl(5.0);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .code(2, 0, 0x12, idx, 0x57, 0xB1);
        return b.build();
    }

    static byte[] badLdc2(String name, boolean isString) {
        ClassFileBuilder b = new ClassFileBuilder(name);
        int idx = isString ? b.string("x") : b.integer(7);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .code(2, 0, 0x14, (idx >> 8) & 0xFF, idx & 0xFF, 0x58, 0xB1);
        return b.build();
    }

    static int[] ldc(int idx) { return new int[] { 0x12, idx }; }
    static int[] ldcw(int idx) { return new int[] { 0x13, (idx >> 8) & 0xFF, idx & 0xFF }; }
    static int[] ldc2(int idx) { return new int[] { 0x14, (idx >> 8) & 0xFF, idx & 0xFF }; }
    static int[] cat(int[] a, int... b) {
        int[] r = new int[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    public static void main(String[] args) throws Throwable {
        expectVerifyError("LdcLong", badLdc("LdcLong", true));
        expectVerifyError("LdcDouble", badLdc("LdcDouble", false));
        expectVerifyError("Ldc2Int", badLdc2("Ldc2Int", false));
        expectVerifyError("Ldc2String", badLdc2("Ldc2String", true));

        // Good class with every legal ldc kind.
        ClassFileBuilder b = new ClassFileBuilder("LdcGood");
        int ci = b.integer(42);
        int cf = b.flt(1.5f);
        int cs = b.string("hello");
        int cc = b.cls("java/lang/String");
        int cmt = b.methodType("(I)Ljava/lang/Integer;");
        int refVal = b.methodref("java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;");
        int cmh = b.methodHandle(6, refVal);
        int cl = b.lng(1234567890123L);
        int cd = b.dbl(2.5);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcInt", "()I")
         .code(1, 0, cat(ldc(ci), 0xAC));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcFloat", "()F")
         .code(1, 0, cat(ldc(cf), 0xAE));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcString", "()Ljava/lang/String;")
         .code(1, 0, cat(ldc(cs), 0xB0));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcClass", "()Ljava/lang/Class;")
         .code(1, 0, cat(ldc(cc), 0xB0));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcMethodType", "()Ljava/lang/invoke/MethodType;")
         .code(1, 0, cat(ldc(cmt), 0xB0));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcMethodHandle", "()Ljava/lang/invoke/MethodHandle;")
         .code(1, 0, cat(ldc(cmh), 0xB0));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldcWInt", "()I")
         .code(1, 0, cat(ldcw(ci), 0xAC));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldc2Long", "()J")
         .code(2, 0, cat(ldc2(cl), 0xAD));
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "ldc2Double", "()D")
         .code(2, 0, cat(ldc2(cd), 0xAF));
        Class<?> good = new DefLoader().def("LdcGood", b.build());

        check(((Integer) good.getMethod("ldcInt").invoke(null)) == 42, "ldc int");
        check(((Float) good.getMethod("ldcFloat").invoke(null)) == 1.5f, "ldc float");
        check("hello".equals(good.getMethod("ldcString").invoke(null)), "ldc String");
        check(good.getMethod("ldcClass").invoke(null) == String.class, "ldc Class");
        check(MethodType.methodType(Integer.class, int.class)
                .equals(good.getMethod("ldcMethodType").invoke(null)), "ldc MethodType");
        MethodHandle mh = (MethodHandle) good.getMethod("ldcMethodHandle").invoke(null);
        check(mh.type().equals(MethodType.methodType(Integer.class, int.class)),
                "ldc MethodHandle has resolved type");
        check(((Integer) mh.invokeExact(7)) == 7, "ldc MethodHandle invokes Integer.valueOf");
        check(((Integer) good.getMethod("ldcWInt").invoke(null)) == 42, "ldc_w int");
        check(((Long) good.getMethod("ldc2Long").invoke(null)) == 1234567890123L, "ldc2_w long");
        check(((Double) good.getMethod("ldc2Double").invoke(null)) == 2.5, "ldc2_w double");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
