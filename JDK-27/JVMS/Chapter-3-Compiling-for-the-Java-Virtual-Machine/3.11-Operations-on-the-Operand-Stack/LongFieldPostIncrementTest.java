/*
 * @test
 * @summary JVMS 3.11: a long field post-increment compiles to aload_0 dup
 *          getfield dup2_x1 lconst_1 ladd putfield lreturn.  The javac output
 *          for nextIndex() is checked instruction by instruction, and an
 *          equivalent hand-written jasm method verifies that the old value is
 *          returned while the field holds the incremented value.
 * @compile NextIndexSequence.jasm
 * @run main LongFieldPostIncrementTest
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.util.ArrayList;
import java.util.List;

public class LongFieldPostIncrementTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder {
        private long index = 0;

        public long nextIndex() {
            return index++;
        }
    }

    static List<Opcode> opcodes(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals(name)) continue;
            List<Opcode> ops = new ArrayList<>();
            for (CodeElement ce : mm.code().orElseThrow()) {
                if (ce instanceof Instruction ins) ops.add(ins.opcode());
            }
            return ops;
        }
        throw new AssertionError("method not found: " + name);
    }

    public static void main(String[] args) throws Exception {
        // javac output for nextIndex().
        byte[] b;
        try (InputStream in = LongFieldPostIncrementTest.class
                .getResourceAsStream("LongFieldPostIncrementTest$Holder.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);
        List<Opcode> expected = List.of(Opcode.ALOAD_0, Opcode.DUP, Opcode.GETFIELD,
                Opcode.DUP2_X1, Opcode.LCONST_1, Opcode.LADD, Opcode.PUTFIELD,
                Opcode.LRETURN);
        List<Opcode> actual = opcodes(cm, "nextIndex");
        check(actual.equals(expected),
                "nextIndex() is aload_0 dup getfield dup2_x1 lconst_1 ladd putfield lreturn (got "
                        + actual + ")");

        Holder h = new Holder();
        check(h.nextIndex() == 0L && h.nextIndex() == 1L,
                "javac-compiled nextIndex returns old values 0 and 1");

        // Hand-written jasm method with the same sequence.
        Class<?> jc = Class.forName("NextIndexSequence");
        Object j = jc.getDeclaredConstructor(long.class).newInstance(5L);
        java.lang.reflect.Method next = jc.getMethod("nextIndex");
        Object r1 = next.invoke(j);
        check(r1.equals(5L), "jasm nextIndex returns old value 5 (got " + r1 + ")");
        check(jc.getField("index").getLong(j) == 6L,
                "jasm nextIndex stored incremented value 6");
        Object r2 = next.invoke(j);
        check(r2.equals(6L), "second jasm nextIndex returns 6 (got " + r2 + ")");
        check(jc.getField("index").getLong(j) == 7L,
                "field holds 7 after second increment");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
