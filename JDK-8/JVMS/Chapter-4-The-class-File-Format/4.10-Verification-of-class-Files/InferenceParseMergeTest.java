/*
 * @test
 * @summary JVMS 4.10.2.2: the type-inference verifier parses code and checks
 *          branch targets, local indices, constant pool reference types,
 *          complete instructions and fall-off; it merges array types per the
 *          documented rules.  Version 49.0 classes with a mid-instruction or
 *          out-of-bounds branch, out-of-range local, getfield on a non-Fieldref,
 *          truncated instruction, or missing return are rejected with
 *          VerifyError; array merges verify and run; narrowing a merged
 *          Object[] to String[] and merging int with float on the stack fail.
 *          Note: JVMS 4.10.2.2 merges int[] with String[] to Object[], but
 *          HotSpot 8's inference verifier merges them to Object; the test
 *          asserts the observed behavior (Object assignment succeeds, array
 *          operation is rejected).
 * @compile InferenceMergeV49.jasm
 * @compile ClassFileBuilder.java
 * @run main InferenceParseMergeTest
 */

public class InferenceParseMergeTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(InferenceParseMergeTest.class.getClassLoader()); }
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

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    static byte[] branchMidInstruction() {
        ClassFileBuilder b = new ClassFileBuilder("V49BranchMid", 49);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(1, 0, new byte[] {
             (byte) 0xa7, 0x00, 0x04,      // goto @4 (middle of sipush at 3)
             0x11, 0x00, 0x01,             // sipush 1
             (byte) 0xb1
         });
        return b.build();
    }

    static byte[] branchOutOfBounds() {
        ClassFileBuilder b = new ClassFileBuilder("V49BranchOob", 49);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(0, 0, new byte[] {
             (byte) 0xa7, 0x00, 0x64,      // goto @100
             (byte) 0xb1
         });
        return b.build();
    }

    static byte[] localOutOfRange() {
        ClassFileBuilder b = new ClassFileBuilder("V49LocalOob", 49);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()I")
         .codeBytes(1, 1, new byte[] {
             0x1b,                         // iload_1 (max_locals 1)
             (byte) 0xac
         });
        return b.build();
    }

    static byte[] getfieldNonFieldref() {
        ClassFileBuilder b = new ClassFileBuilder("V49GetfieldNonFieldref", 49);
        int mref = b.methodref("java/lang/Object", "hashCode", "()I");
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m",
                    "(Ljava/lang/Object;)I")
         .codeBytes(1, 1, new byte[] {
             0x2a,                         // aload_0
             (byte) 0xb4, (byte) (mref >> 8), (byte) mref, // getfield #Methodref
             (byte) 0xac
         });
        return b.build();
    }

    static byte[] codeEndsMidInstruction() {
        ClassFileBuilder b = new ClassFileBuilder("V49TruncatedCode", 49);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(1, 0, new byte[] {
             0x10                          // bipush without operand
         });
        return b.build();
    }

    static byte[] fallsOffEnd() {
        ClassFileBuilder b = new ClassFileBuilder("V49FallOff", 49);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(0, 0, new byte[] {
             0x00                          // nop, no return
         });
        return b.build();
    }

    public static void main(String[] args) throws Exception {
        expectVerifyError("V49BranchMid", branchMidInstruction());
        expectVerifyError("V49BranchOob", branchOutOfBounds());
        expectVerifyError("V49LocalOob", localOutOfRange());
        expectVerifyError("V49GetfieldNonFieldref", getfieldNonFieldref());
        expectVerifyError("V49TruncatedCode", codeEndsMidInstruction());
        expectVerifyError("V49FallOff", fallsOffEnd());
        expectVerifyError("V49MergeArrayNarrowReturn");
        expectVerifyError("V49StackPrimitiveMerge");
        expectVerifyError("V49MergeIntStrArrayOp");

        Class<?> g = Class.forName("V49MergeGood");
        check(g.getMethod("objArrayAndStr2D", int.class).invoke(null, 0) == null
                && g.getMethod("objArrayAndStr2D", int.class).invoke(null, 1) == null,
                "Object[]/String[][] merge to Object[]");
        Object r0 = g.getMethod("strAndInt", int.class).invoke(null, 0);
        Object r1 = g.getMethod("strAndInt", int.class).invoke(null, 1);
        check(r0 instanceof Integer[] && r1 instanceof String[],
                "String[]/Integer[] merge to Object[] and execute");
        Object a0 = g.getMethod("intAndStr", int.class).invoke(null, 0);
        Object a1 = g.getMethod("intAndStr", int.class).invoke(null, 1);
        check(a0 instanceof String[] && a1 instanceof int[],
                "int[]/String[] merge to a reference usable as Object");
        expectVerifyError("V49MergeIntStrArrayOp");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
