/*
 * @test
 * @summary JVMS 3.13: a finally clause is duplicated at every exit point, so it
 *          runs on normal completion, return, break, continue and abrupt
 *          (throw) completion; an exception thrown by the finally block
 *          replaces the original exception.  The duplication is checked from
 *          the compiled class file (no jsr instruction).
 * @run main CompilingFinally
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.InvokeInstruction;

public class CompilingFinally {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int[] log = new int[16];
    static int idx = 0;

    static void record(int v) { log[idx++] = v; }

    static int returnsNormally() {
        try {
            return 1;
        } finally {
            record(1);
        }
    }

    // Has both a normal exit (return 4) and an abrupt exit (throw) so javac
    // duplicates the finally body at both exit points.
    static int throwsAndCatches(int mode) {
        try {
            try {
                if (mode == 0) throw new RuntimeException();
                return 4;
            } finally {
                record(2);
            }
        } catch (RuntimeException e) {
            return 3;
        }
    }

    static int loopWithBreakAndContinue() {
        int sum = 0;
        for (int i = 0; i < 5; i++) {
            try {
                if (i == 1) continue;
                if (i == 3) break;
                sum += i;
            } finally {
                record(3);
            }
        }
        return sum;
    }

    static Class<? extends Throwable> finallyReplaces() {
        try {
            try {
                throw new IllegalArgumentException("original");
            } finally {
                throw new IllegalStateException("replacement");
            }
        } catch (RuntimeException e) {
            check("replacement".equals(e.getMessage()),
                    "finally-thrown exception message preserved");
            check(e.getSuppressed().length == 0,
                    "original exception is discarded, not suppressed");
            return e.getClass();
        }
    }

    static int countRecordCalls(CodeModel code) {
        int n = 0;
        for (CodeElement ce : code) {
            if (ce instanceof InvokeInstruction inv
                    && inv.opcode() == Opcode.INVOKESTATIC
                    && inv.name().stringValue().equals("record")) {
                n++;
            }
        }
        return n;
    }

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name))
                return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    public static void main(String[] args) throws Exception {
        check(returnsNormally() == 1, "normal return");
        check(throwsAndCatches(0) == 3, "abrupt exit caught");
        check(throwsAndCatches(1) == 4, "normal return from try/finally");
        check(loopWithBreakAndContinue() == 2, "break/continue loop sum");

        check(idx == 7, "expected 7 finally executions, got " + idx);
        int[] expected = { 1, 2, 2, 3, 3, 3, 3 };
        for (int i = 0; i < 7; i++)
            check(log[i] == expected[i], "log[" + i + "] == " + expected[i]
                    + " (got " + log[i] + ")");

        Class<? extends Throwable> replaced = finallyReplaces();
        check(replaced == IllegalStateException.class,
                "finally exception replaces original (got " + replaced.getName() + ")");

        // Bytecode: the finally body is copied at each exit point and no jsr
        // instruction is used (JVMS 3.13, class-file version >= 50).
        byte[] b;
        try (InputStream in = CompilingFinally.class
                .getResourceAsStream("CompilingFinally.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);
        check(countRecordCalls(codeOf(cm, "returnsNormally")) == 2,
                "returnsNormally duplicates finally at normal and abrupt exits");
        check(countRecordCalls(codeOf(cm, "throwsAndCatches")) == 2,
                "throwsAndCatches duplicates finally at normal and abrupt exits");
        check(countRecordCalls(codeOf(cm, "loopWithBreakAndContinue")) >= 4,
                "loopWithBreakAndContinue duplicates finally at break/continue/abrupt exits");
        for (MethodModel mm : cm.methods()) {
            if (mm.code().isEmpty()) continue;
            for (CodeElement ce : mm.code().get()) {
                if (ce instanceof Instruction ins
                        && (ins.opcode() == Opcode.JSR || ins.opcode() == Opcode.JSR_W)) {
                    throw new AssertionError("unexpected jsr in " + mm.methodName());
                }
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
