/*
 * @test
 * @summary JVMS 3.5: a double comparison with < compiles to dcmpg and one with
 *          > compiles to dcmpl so that NaN behaves uniformly (both comparisons
 *          are false); while loops compile with a conditional branch and a
 *          backward goto.  Note: javac 27 places the loop test at the top of
 *          the while loop (branch out on exit) instead of the bottom-tested
 *          goto-first example shown in JVMS 3.5; the test asserts the actual
 *          javac 27 shape plus the runtime results for NaN, infinities and
 *          signed zeros.
 * @modules jdk.compiler
 * @run main MoreControlCompilationTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.Label;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.BranchInstruction;
import java.lang.classfile.instruction.ConstantInstruction;
import java.lang.classfile.instruction.IncrementInstruction;
import java.lang.classfile.instruction.LabelTarget;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class MoreControlCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec35 {\n" +
        "    public boolean lessThan100(double d) { return d < 100.0; }\n" +
        "    public boolean greaterThan100(double d) { return d > 100.0; }\n" +
        "    public void whileInt() { int i = 0; while (i < 100) { i++; } }\n" +
        "    public void whileDouble() { double i = 0.0; while (i < 100.0) { i++; } }\n" +
        "}\n";

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name)) return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    static List<Instruction> instructions(CodeModel code) {
        List<Instruction> list = new ArrayList<>();
        for (CodeElement ce : code) if (ce instanceof Instruction ins) list.add(ins);
        return list;
    }

    static List<Opcode> opcodes(List<Instruction> ins) {
        List<Opcode> ops = new ArrayList<>();
        for (Instruction i : ins) ops.add(i.opcode());
        return ops;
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
                    Integer t = pos.get(b.target());
                    if (t != null && t <= idx) return true;
                }
                idx++;
            }
        }
        return false;
    }

    static boolean hasDouble100(List<Instruction> ins) {
        for (Instruction i : ins) {
            if (i.opcode() == Opcode.LDC2_W
                    && i instanceof ConstantInstruction.LoadConstantInstruction c
                    && c.constantValue() instanceof Double d && d == 100.0d) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms35");
        try {
            Path src = dir.resolve("Spec35.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec35 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec35.class")));

            // d < 100.0 uses dcmpg; d > 100.0 uses dcmpl.
            List<Opcode> lt = opcodes(instructions(codeOf(cm, "lessThan100")));
            check(lt.equals(List.of(Opcode.DLOAD_1, Opcode.LDC2_W, Opcode.DCMPG,
                            Opcode.IFGE, Opcode.ICONST_1, Opcode.GOTO,
                            Opcode.ICONST_0, Opcode.IRETURN)),
                    "lessThan100 uses dload_1 ldc2_w dcmpg ifge (got " + lt + ")");
            List<Opcode> gt = opcodes(instructions(codeOf(cm, "greaterThan100")));
            check(gt.equals(List.of(Opcode.DLOAD_1, Opcode.LDC2_W, Opcode.DCMPL,
                            Opcode.IFLE, Opcode.ICONST_1, Opcode.GOTO,
                            Opcode.ICONST_0, Opcode.IRETURN)),
                    "greaterThan100 uses dload_1 ldc2_w dcmpl ifle (got " + gt + ")");

            // whileInt: iconst_0, istore_1, ..., bipush 100, if_icmpge, iinc, goto.
            CodeModel wiCode = codeOf(cm, "whileInt");
            List<Instruction> wi = instructions(wiCode);
            List<Opcode> wiOps = opcodes(wi);
            check(wiOps.contains(Opcode.ICONST_0) && wiOps.contains(Opcode.ISTORE_1),
                    "whileInt initializes i with iconst_0/istore_1");
            check(wiOps.contains(Opcode.BIPUSH) && wiOps.contains(Opcode.IF_ICMPGE),
                    "whileInt tests i < 100 with bipush and if_icmpge");
            check(wi.stream().anyMatch(i -> i instanceof IncrementInstruction inc
                            && inc.slot() == 1 && inc.constant() == 1),
                    "whileInt increments i with iinc");
            check(hasBackwardGoto(wiCode), "whileInt loops with a backward goto");

            // whileDouble: dconst_0, dstore_1, ldc2_w 100.0, dcmpg, dconst_1, dadd, goto.
            CodeModel wdCode = codeOf(cm, "whileDouble");
            List<Instruction> wd = instructions(wdCode);
            List<Opcode> wdOps = opcodes(wd);
            check(wdOps.contains(Opcode.DCONST_0) && wdOps.contains(Opcode.DSTORE_1),
                    "whileDouble initializes i with dconst_0/dstore_1");
            check(hasDouble100(wd), "whileDouble compares against ldc2_w 100.0");
            check(wdOps.contains(Opcode.DCMPG) && (wdOps.contains(Opcode.IFGE) || wdOps.contains(Opcode.IFLT)),
                    "whileDouble uses dcmpg followed by a conditional branch");
            check(wdOps.contains(Opcode.DCONST_1) && wdOps.contains(Opcode.DADD),
                    "whileDouble increments with dconst_1/dadd");
            check(hasBackwardGoto(wdCode), "whileDouble loops with a backward goto");

            // Runtime: NaN, infinities and signed zeros behave uniformly.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{out.toUri().toURL()}, MoreControlCompilationTest.class.getClassLoader())) {
                Class<?> c = Class.forName("Spec35", true, cl);
                Object inst = c.getDeclaredConstructor().newInstance();
                var ltM = c.getMethod("lessThan100", double.class);
                var gtM = c.getMethod("greaterThan100", double.class);
                double[] vals = {Double.NaN, Double.POSITIVE_INFINITY,
                                 Double.NEGATIVE_INFINITY, 0.0, -0.0, 100.0, 99.9, 100.1};
                boolean[] expectLt = {false, false, true, true, true, false, true, false};
                boolean[] expectGt = {false, true, false, false, false, false, false, true};
                for (int i = 0; i < vals.length; i++) {
                    boolean rLt = (Boolean) ltM.invoke(inst, vals[i]);
                    boolean rGt = (Boolean) gtM.invoke(inst, vals[i]);
                    check(rLt == expectLt[i],
                            "lessThan100(" + vals[i] + ") == " + expectLt[i]);
                    check(rGt == expectGt[i],
                            "greaterThan100(" + vals[i] + ") == " + expectGt[i]);
                }
            }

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
