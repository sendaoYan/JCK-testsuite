/*
 * @test
 * @summary JVMS 3.3: arithmetic on int, long, float, and double compiles to the
 *          type-specialized iadd/ladd/fadd/dadd family; int overflow wraps.
 *          Operands are passed as method parameters so javac cannot constant-fold
 *          them, and the emitted opcodes are checked from the class file.
 * @run main CompilingArithmetic
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;

public class CompilingArithmetic {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int addInt(int a, int b) { return a + b; }
    static long addLong(long a, long b) { return a + b; }
    static float addFloat(float a, float b) { return a + b; }
    static double addDouble(double a, double b) { return a + b; }

    static void checkOpcode(String method, Opcode expected) throws Exception {
        byte[] b;
        try (InputStream in = CompilingArithmetic.class
                .getResourceAsStream("CompilingArithmetic.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals(method)) continue;
            CodeModel code = mm.code().orElseThrow();
            boolean found = false;
            for (CodeElement ce : code) {
                if (ce instanceof Instruction ins && ins.opcode() == expected) {
                    found = true;
                    break;
                }
            }
            check(found, method + " emits " + expected);
            return;
        }
        throw new AssertionError("method not found: " + method);
    }

    public static void main(String[] args) throws Exception {
        check(addInt(7, 5) == 12, "int add");
        check(addLong(1099511627776L, 1L) == 1099511627777L, "long add");
        check(addFloat(1.5f, 1.5f) == 3.0f, "float add");
        check(addDouble(10.0, 4.0) == 14.0, "double add");

        // int arithmetic wraps modulo 2^32 (iadd semantics)
        check(addInt(Integer.MAX_VALUE, 1) == Integer.MIN_VALUE, "int overflow wrap");

        checkOpcode("addInt", Opcode.IADD);
        checkOpcode("addLong", Opcode.LADD);
        checkOpcode("addFloat", Opcode.FADD);
        checkOpcode("addDouble", Opcode.DADD);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
