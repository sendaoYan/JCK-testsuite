/*
 * @test
 * @summary JVMS 4.10.1.4 / 4.10.1.6: StackMapTable frames must match the
 *          incoming type state.  A frame whose operand-stack length differs
 *          from a branch path, a frame declaring a long local over an int, a
 *          constructor frame missing uninitializedThis/flagThisUninit, a
 *          non-constructor frame with uninitializedThis, a frame offset in the
 *          middle of an instruction or past the end of the code, and code
 *          after an unconditional branch without a frame are all rejected
 *          (VerifyError or ClassFormatError).  A well-formed frame passes.
 * @compile ClassFileBuilder.java
 * @run main StackMapFrameRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class StackMapFrameRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(StackMapFrameRulesTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    static void expectLinkageError(String name, byte[] bytes) {
        try {
            DefLoader l = new DefLoader();
            l.def(name, bytes);
            Class.forName(name, true, l);
            throw new AssertionError(name + ": no VerifyError/ClassFormatError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (ClassFormatError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError/ClassFormatError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    // StackMapTable body builder.
    static class SMT {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(b);
        int count;
        SMT() { try { d.writeShort(0); } catch (Exception e) { throw new RuntimeException(e); } }
        void put(int... v) { for (int x : v) try { d.writeByte(x); } catch (Exception e) { throw new RuntimeException(e); } }
        void u2(int v) { try { d.writeShort(v); } catch (Exception e) { throw new RuntimeException(e); } }
        SMT sameFrame(int delta) { count++; put(delta); return this; }
        SMT fullFrame(int delta, int[] locals, int[] stack) {
            count++;
            put(255); u2(delta);
            u2(locals.length);
            for (int t : locals) {
                if (t >= 0x10000) { put(7); u2(t & 0xFFFF); } else put(t);
            }
            u2(stack.length);
            for (int t : stack) {
                if (t >= 0x10000) { put(7); u2(t & 0xFFFF); } else put(t);
            }
            return this;
        }
        byte[] bytes() {
            try {
                d.flush();
                byte[] raw = b.toByteArray();
                raw[0] = (byte) (count >> 8);
                raw[1] = (byte) count;
                return raw;
            } catch (Exception e) { throw new RuntimeException(e); }
        }
    }

    static byte[] branchDepthMismatch() {
        ClassFileBuilder b = new ClassFileBuilder("BranchDepthMismatch");
        SMT smt = new SMT();
        smt.sameFrame(8);                                   // @8 locals [int], stack []
        smt.fullFrame(0, new int[] { 1 }, new int[] { 1 }); // @9 locals [int], stack [int]
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "(I)I")
         .codeBytes(1, 1, new byte[] {
             0x1a,                         // iload_0
             (byte) 0x99, 0x00, 0x07,      // ifeq @8
             0x04,                         // iconst_1
             (byte) 0xa7, 0x00, 0x04,      // goto @9
             0x00,                         // @8: nop
             (byte) 0xac                    // @9: ireturn
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] localsLongVsInt() {
        ClassFileBuilder b = new ClassFileBuilder("LocalsLongVsInt");
        SMT smt = new SMT();
        smt.fullFrame(5, new int[] { 4 }, new int[0]);      // @5 locals [long]
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(1, 2, new byte[] {
             0x03,                         // iconst_0
             0x3b,                         // istore_0
             (byte) 0xa7, 0x00, 0x03,      // goto @5
             (byte) 0xb1                    // @5: return
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] ctorFrame(boolean withUninitThis) {
        String name = withUninitThis ? "CtorFrameUninitThisGood" : "CtorFrameMissingFlag";
        ClassFileBuilder b = new ClassFileBuilder(name);
        int superInit = b.methodref("java/lang/Object", "<init>", "()V");
        int objClass = b.cls("java/lang/Object");
        SMT smt = new SMT();
        int[] locals = new int[] { withUninitThis ? 6 : (0x10000 | objClass) };
        smt.fullFrame(3, locals, new int[0]);              // @3
        b.addMethod(ClassFileBuilder.ACC_PUBLIC, "<init>", "()V")
         .codeBytes(1, 1, new byte[] {
             (byte) 0xa7, 0x00, 0x03,      // goto @3
             0x2a,                         // @3: aload_0
             (byte) 0xb7, (byte) (superInit >> 8), (byte) superInit, // invokespecial
             (byte) 0xb1                    // return
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] nonCtorFrameUninitThis() {
        ClassFileBuilder b = new ClassFileBuilder("NonCtorFrameUninitThis");
        SMT smt = new SMT();
        smt.fullFrame(3, new int[] { 6 }, new int[0]);      // @3 locals [uninitializedThis]
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(0, 1, new byte[] {
             (byte) 0xa7, 0x00, 0x03,      // goto @3
             (byte) 0xb1                    // @3: return
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] frameOffsetMidInstruction() {
        ClassFileBuilder b = new ClassFileBuilder("FrameOffsetMidInstruction");
        SMT smt = new SMT();
        smt.sameFrame(1);                                   // frame at offset 1 (inside sipush)
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()I")
         .codeBytes(1, 0, new byte[] {
             0x11, 0x00, 0x01,             // sipush 1
             (byte) 0xac                    // ireturn
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] frameOffsetPastEnd() {
        ClassFileBuilder b = new ClassFileBuilder("FrameOffsetPastEnd");
        SMT smt = new SMT();
        smt.sameFrame(10);                                  // offset 10, code length 2
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()I")
         .codeBytes(1, 0, new byte[] {
             0x04,                         // iconst_1
             (byte) 0xac                    // ireturn
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] codeAfterGotoNoFrame() {
        ClassFileBuilder b = new ClassFileBuilder("CodeAfterGotoNoFrame");
        SMT smt = new SMT();                                // zero frames
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(0, 0, new byte[] {
             (byte) 0xa7, 0x00, 0x00,      // goto @0
             (byte) 0xb1                    // @3: return (dead code, no frame)
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] gotoNoFrameAtTarget() {
        ClassFileBuilder b = new ClassFileBuilder("GotoNoFrameAtTarget");
        SMT smt = new SMT();                                // zero frames
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(0, 0, new byte[] {
             (byte) 0xa7, 0x00, 0x03,      // goto @3
             (byte) 0xb1                    // @3: return, no frame
         }).stackMap(smt.bytes());
        return b.build();
    }

    static byte[] frameRulesGood() {
        ClassFileBuilder b = new ClassFileBuilder("FrameRulesGood");
        SMT smt = new SMT();
        smt.sameFrame(8);                                   // @8 locals [int], stack []
        smt.fullFrame(0, new int[] { 1 }, new int[] { 1 }); // @9 locals [int], stack [int]
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "(I)I")
         .codeBytes(1, 1, new byte[] {
             0x1a,                         // iload_0
             (byte) 0x99, 0x00, 0x07,      // ifeq @8
             0x04,                         // iconst_1
             (byte) 0xa7, 0x00, 0x04,      // goto @9
             0x05,                         // @8: iconst_2
             (byte) 0xac                    // @9: ireturn
         }).stackMap(smt.bytes());
        return b.build();
    }

    public static void main(String[] args) throws Exception {
        expectLinkageError("BranchDepthMismatch", branchDepthMismatch());
        expectLinkageError("LocalsLongVsInt", localsLongVsInt());
        expectLinkageError("CtorFrameMissingFlag", ctorFrame(false));
        expectLinkageError("NonCtorFrameUninitThis", nonCtorFrameUninitThis());
        expectLinkageError("FrameOffsetMidInstruction", frameOffsetMidInstruction());
        expectLinkageError("FrameOffsetPastEnd", frameOffsetPastEnd());
        expectLinkageError("CodeAfterGotoNoFrame", codeAfterGotoNoFrame());
        expectLinkageError("GotoNoFrameAtTarget", gotoNoFrameAtTarget());

        // Positive constructor frame declaring uninitializedThis.
        DefLoader l = new DefLoader();
        Class<?> ctor = l.def("CtorFrameUninitThisGood", ctorFrame(true));
        check(ctor.newInstance() != null, "constructor frame with uninitializedThis loads and runs");

        Class<?> good = new DefLoader().def("FrameRulesGood", frameRulesGood());
        check((Integer) good.getMethod("m", int.class).invoke(null, 1) == 1,
                "good frame: non-zero branch returns 1");
        check((Integer) good.getMethod("m", int.class).invoke(null, 0) == 2,
                "good frame: zero branch returns 2");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
