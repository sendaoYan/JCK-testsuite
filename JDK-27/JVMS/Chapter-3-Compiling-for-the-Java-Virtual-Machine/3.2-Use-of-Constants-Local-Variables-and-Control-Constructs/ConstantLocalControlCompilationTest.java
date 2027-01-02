/*
 * @test
 * @summary JVMS 3.2: compilation of the spin/dspin/doubleLocals/sspin
 *          examples.  Small int constants use iconst_<i>, 100 uses bipush,
 *          ++ uses iinc, int locals use iload/istore; a double loop uses
 *          dconst_0/dstore_1/dload_1/ldc2_w/dcmpg/iflt/dconst_1/dadd; double
 *          arguments use dload_1 and dload_3; a short loop is computed in int
 *          and truncated with i2s.  javac 27 emits the loop test at the top
 *          (if_icmpge) rather than the goto-first layout shown as an example
 *          in JVMS 3.2, so the test asserts the instruction families and the
 *          actual loop shape.
 * @modules jdk.compiler
 * @run main ConstantLocalControlCompilationTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeKind;
import java.lang.classfile.instruction.BranchInstruction;
import java.lang.classfile.Label;
import java.lang.classfile.instruction.ConstantInstruction;
import java.lang.classfile.instruction.ConvertInstruction;
import java.lang.classfile.instruction.IncrementInstruction;
import java.lang.classfile.instruction.LabelTarget;
import java.lang.classfile.instruction.LoadInstruction;
import java.lang.classfile.instruction.StoreInstruction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ConstantLocalControlCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec32 {\n" +
        "    void spin() { int i; for (i = 0; i < 100; i++) { } }\n" +
        "    void dspin() { double i; for (i = 0.0; i < 100.0; i++) { } }\n" +
        "    double doubleLocals(double d1, double d2) { return d1 + d2; }\n" +
        "    void sspin() { short i; for (i = 0; i < 100; i++) { } }\n" +
        "}\n";

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name))
                return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    static List<Instruction> instructions(ClassModel cm, String name) {
        List<Instruction> list = new ArrayList<>();
        for (CodeElement ce : codeOf(cm, name)) {
            if (ce instanceof Instruction ins) list.add(ins);
        }
        return list;
    }

    static List<Opcode> opcodes(List<Instruction> ins) {
        List<Opcode> ops = new ArrayList<>();
        for (Instruction i : ins) ops.add(i.opcode());
        return ops;
    }

    static boolean has(List<Instruction> ins, Opcode op) {
        for (Instruction i : ins) if (i.opcode() == op) return true;
        return false;
    }

    static boolean hasIntConstant(List<Instruction> ins, Opcode op, int value) {
        for (Instruction i : ins) {
            if (i.opcode() == op && i instanceof ConstantInstruction.ArgumentConstantInstruction c
                    && c.constantValue() == value) {
                return true;
            }
        }
        return false;
    }

    static boolean hasLoad(List<Instruction> ins, Opcode op, int slot, TypeKind kind) {
        for (Instruction i : ins) {
            if (i.opcode() == op && i instanceof LoadInstruction l
                    && l.slot() == slot && l.typeKind() == kind) {
                return true;
            }
        }
        return false;
    }

    static boolean hasStore(List<Instruction> ins, Opcode op, int slot, TypeKind kind) {
        for (Instruction i : ins) {
            if (i.opcode() == op && i instanceof StoreInstruction s
                    && s.slot() == slot && s.typeKind() == kind) {
                return true;
            }
        }
        return false;
    }

    static boolean hasIinc(List<Instruction> ins, int slot, int delta) {
        for (Instruction i : ins) {
            if (i instanceof IncrementInstruction inc
                    && inc.slot() == slot && inc.constant() == delta) {
                return true;
            }
        }
        return false;
    }

    static boolean hasBackwardGoto(CodeModel code) {
        Map<Label, Integer> pos = new HashMap<>();
        int idx = 0;
        for (CodeElement ce : code) {
            if (ce instanceof LabelTarget lt) pos.put(lt.label(), idx);
            else if (ce instanceof Instruction) idx++;
        }
        idx = 0;
        for (CodeElement ce : code) {
            if (ce instanceof Instruction ins) {
                if (ins.opcode() == Opcode.GOTO && ins instanceof BranchInstruction b) {
                    Integer target = pos.get(b.target());
                    if (target != null && target <= idx) return true;
                }
                idx++;
            }
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms32");
        try {
            Path src = dir.resolve("Spec32.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec32 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec32.class")));

            // spin: iconst_0/istore_1/iload_1/bipush 100/if_icmp*/iinc/goto/return.
            List<Instruction> spin = instructions(cm, "spin");
            check(has(spin, Opcode.ICONST_0), "spin pushes 0 with iconst_0");
            check(hasStore(spin, Opcode.ISTORE_1, 1, TypeKind.INT),
                    "spin stores i in local 1 with istore_1");
            check(hasLoad(spin, Opcode.ILOAD_1, 1, TypeKind.INT),
                    "spin loads i from local 1 with iload_1");
            check(hasIntConstant(spin, Opcode.BIPUSH, 100), "spin pushes 100 with bipush");
            check(has(spin, Opcode.IF_ICMPGE) || has(spin, Opcode.IF_ICMPLT),
                    "spin compares ints with if_icmp*");
            check(hasIinc(spin, 1, 1), "spin increments local 1 by 1 with iinc");
            check(hasBackwardGoto(codeOf(cm, "spin")), "spin loops with a backward goto");
            check(has(spin, Opcode.RETURN), "spin returns with return");

            // dspin: dconst_0/dstore_1/dload_1/ldc2_w 100.0/dcmpg/if*/dconst_1/dadd.
            List<Instruction> dspin = instructions(cm, "dspin");
            check(has(dspin, Opcode.DCONST_0), "dspin pushes 0.0 with dconst_0");
            check(hasStore(dspin, Opcode.DSTORE_1, 1, TypeKind.DOUBLE),
                    "dspin stores i in local pair 1-2 with dstore_1");
            check(hasLoad(dspin, Opcode.DLOAD_1, 1, TypeKind.DOUBLE),
                    "dspin loads i from local pair 1-2 with dload_1");
            boolean ldc2w100 = false;
            for (Instruction i : dspin) {
                if (i.opcode() == Opcode.LDC2_W
                        && i instanceof ConstantInstruction.LoadConstantInstruction c
                        && c.constantValue() instanceof Double d && d == 100.0d) {
                    ldc2w100 = true;
                }
            }
            check(ldc2w100, "dspin pushes 100.0 with ldc2_w");
            check(has(dspin, Opcode.DCMPG), "dspin compares doubles with dcmpg");
            check(has(dspin, Opcode.IFGE) || has(dspin, Opcode.IFLT),
                    "dspin branches on the dcmpg result with iflt/ifge");
            check(has(dspin, Opcode.DCONST_1), "dspin pushes 1.0 with dconst_1");
            check(has(dspin, Opcode.DADD), "dspin adds 1.0 with dadd");
            check(hasBackwardGoto(codeOf(cm, "dspin")), "dspin loops with a backward goto");

            // doubleLocals: dload_1, dload_3, dadd, dreturn.
            List<Instruction> dl = instructions(cm, "doubleLocals");
            check(opcodes(dl).equals(List.of(Opcode.DLOAD_1, Opcode.DLOAD_3,
                            Opcode.DADD, Opcode.DRETURN)),
                    "doubleLocals is dload_1 dload_3 dadd dreturn (got "
                            + opcodes(dl) + ")");
            check(hasLoad(dl, Opcode.DLOAD_3, 3, TypeKind.DOUBLE),
                    "second double argument is loaded from local pair 3-4");

            // sspin: computed in int, truncated back with i2s.
            List<Instruction> sspin = instructions(cm, "sspin");
            check(has(sspin, Opcode.ICONST_0), "sspin initializes with iconst_0");
            check(hasIntConstant(sspin, Opcode.BIPUSH, 100), "sspin pushes 100 with bipush");
            check(has(sspin, Opcode.IF_ICMPGE) || has(sspin, Opcode.IF_ICMPLT),
                    "sspin compares ints with if_icmp*");
            check(has(sspin, Opcode.IADD), "sspin increments with int add");
            boolean i2s = false;
            for (Instruction i : sspin) {
                if (i instanceof ConvertInstruction c
                        && c.fromType() == TypeKind.INT && c.toType() == TypeKind.SHORT) {
                    i2s = true;
                }
            }
            check(i2s, "sspin narrows the loop variable back to short with i2s");
            check(hasStore(sspin, Opcode.ISTORE_1, 1, TypeKind.INT),
                    "sspin stores the short loop variable as an int local");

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
