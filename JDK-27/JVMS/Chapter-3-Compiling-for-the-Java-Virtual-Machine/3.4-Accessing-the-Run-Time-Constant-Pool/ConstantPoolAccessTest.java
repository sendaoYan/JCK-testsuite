/*
 * @test
 * @summary JVMS 3.4: ldc and ldc_w access run-time constant pool entries of
 *          types other than long and double, and ldc2_w accesses all long and
 *          double values.  Small integral constants use iconst_<i>, bipush or
 *          sipush, and small floating-point constants may use fconst_<f> /
 *          dconst_<d>.  ldc_w is used in place of ldc when the constant pool
 *          index exceeds 255.  The javac output is inspected with the
 *          ClassFile API.
 * @modules jdk.compiler
 * @run main ConstantPoolAccessTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.ConstantInstruction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ConstantPoolAccessTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec34 {\n" +
        "    void useManyNumeric() {\n" +
        "        int i = 100;\n" +
        "        int j = 1000000;\n" +
        "        int k = 1000;\n" +
        "        long l1 = 1;\n" +
        "        long l2 = 0xffffffffL;\n" +
        "        double d = 2.2;\n" +
        "        double d0 = 0.0;\n" +
        "        double d1 = 1.0;\n" +
        "        float f0 = 0.0f;\n" +
        "        float f1 = 1.0f;\n" +
        "        float f2 = 2.0f;\n" +
        "        boolean b = true;\n" +
        "        Object o = null;\n" +
        "        sink(i, j, k, l1, l2, d, d0, d1, f0, f1, f2, b, o);\n" +
        "    }\n" +
        "    void sink(Object... xs) { }\n" +
        "}\n";

    static List<Instruction> instructions(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals(name)) continue;
            List<Instruction> list = new ArrayList<>();
            for (CodeElement ce : mm.code().orElseThrow()) {
                if (ce instanceof Instruction ins) list.add(ins);
            }
            return list;
        }
        throw new AssertionError("method not found: " + name);
    }

    static boolean hasIntConst(List<Instruction> ins, Opcode op, int value) {
        for (Instruction i : ins) {
            if (i.opcode() == op && i instanceof ConstantInstruction.ArgumentConstantInstruction c
                    && c.constantValue() == value) {
                return true;
            }
        }
        return false;
    }

    static boolean hasLoadConst(List<Instruction> ins, Opcode op, Object value) {
        for (Instruction i : ins) {
            if (i.opcode() == op && i instanceof ConstantInstruction.LoadConstantInstruction c
                    && value.equals(c.constantValue())) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms34");
        try {
            Path src = dir.resolve("src");
            Path out = dir.resolve("out");
            Files.createDirectories(src);
            Files.createDirectories(out);
            Files.writeString(src.resolve("Spec34.java"), SOURCE);

            // 300 distinct int constants push the constant pool index above 255.
            StringBuilder many = new StringBuilder();
            many.append("public class Many {\n    static int many() {\n        int s = 0;\n");
            for (int i = 0; i < 300; i++) many.append("        s += ").append(100000 + i).append(";\n");
            many.append("        return s;\n    }\n}\n");
            Files.writeString(src.resolve("Many.java"), many.toString());

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(),
                    src.resolve("Spec34.java").toString(),
                    src.resolve("Many.java").toString());
            check(rc == 0, "sources compile (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec34.class")));
            List<Instruction> ins = instructions(cm, "useManyNumeric");

            check(hasIntConst(ins, Opcode.BIPUSH, 100), "100 compiles to bipush 100");
            check(hasIntConst(ins, Opcode.SIPUSH, 1000), "1000 compiles to sipush 1000");
            check(hasLoadConst(ins, Opcode.LDC, Integer.valueOf(1000000)),
                    "1000000 compiles to ldc of an Integer constant");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.LCONST_1),
                    "1L compiles to lconst_1");
            check(hasLoadConst(ins, Opcode.LDC2_W, Long.valueOf(0xffffffffL)),
                    "0xffffffffL compiles to ldc2_w of a Long constant");
            check(hasLoadConst(ins, Opcode.LDC2_W, Double.valueOf(2.2)),
                    "2.2 compiles to ldc2_w of a Double constant");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.DCONST_0),
                    "0.0 compiles to dconst_0");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.DCONST_1),
                    "1.0 compiles to dconst_1");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.FCONST_0),
                    "0.0f compiles to fconst_0");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.FCONST_1),
                    "1.0f compiles to fconst_1");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.FCONST_2),
                    "2.0f compiles to fconst_2");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.ICONST_1),
                    "true compiles to iconst_1");
            check(ins.stream().anyMatch(i -> i.opcode() == Opcode.ACONST_NULL),
                    "null compiles to aconst_null");

            // Many: with more than 255 constant pool entries javac uses ldc_w.
            ClassModel manyCm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Many.class")));
            List<Instruction> mins = instructions(manyCm, "many");
            int ldc = 0, ldcW = 0, ldc2w = 0;
            for (Instruction i : mins) {
                if (i.opcode() == Opcode.LDC) ldc++;
                if (i.opcode() == Opcode.LDC_W) ldcW++;
                if (i.opcode() == Opcode.LDC2_W) ldc2w++;
            }
            check(ldc + ldcW == 300,
                    "300 int constants loaded with ldc/ldc_w (ldc=" + ldc + ", ldc_w=" + ldcW + ")");
            check(ldcW > 0, "javac uses ldc_w when the constant pool index exceeds 255 (ldc_w=" + ldcW + ")");
            check(ldc > 0, "javac still uses ldc for low constant pool indices (ldc=" + ldc + ")");
            check(ldc2w == 0, "no long/double constants are loaded with ldc2_w in Many");

            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(dir);
        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
