/*
 * @test
 * @summary JVMS 3.10: a switch with dense case labels compiles to tableswitch and
 *          a switch with sparse labels to lookupswitch (case keys strictly
 *          increasing); both dispatch correctly.
 * @run main CompilingSwitches
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.instruction.LookupSwitchInstruction;
import java.lang.classfile.instruction.SwitchCase;
import java.lang.classfile.instruction.TableSwitchInstruction;
import java.util.ArrayList;
import java.util.List;

public class CompilingSwitches {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int dense(int x) {
        switch (x) {
            case 0: return 100;
            case 1: return 101;
            case 2: return 102;
            case 3: return 103;
            default: return -1;
        }
    }

    static int sparse(int x) {
        switch (x) {
            case 1: return 1;
            case 1000: return 1000;
            case 100000: return 100000;
            default: return -1;
        }
    }

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name))
                return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    public static void main(String[] args) throws Exception {
        for (int i = 0; i <= 3; i++)
            if (dense(i) != 100 + i) throw new AssertionError("dense case " + i);
        if (dense(99) != -1) throw new AssertionError("dense default");

        if (sparse(1) != 1 || sparse(1000) != 1000 || sparse(100000) != 100000)
            throw new AssertionError("sparse cases");
        if (sparse(2) != -1) throw new AssertionError("sparse default");

        byte[] b;
        try (InputStream in = CompilingSwitches.class
                .getResourceAsStream("CompilingSwitches.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);

        TableSwitchInstruction table = null;
        for (CodeElement ce : codeOf(cm, "dense")) {
            if (ce instanceof TableSwitchInstruction ts) table = ts;
            if (ce instanceof LookupSwitchInstruction)
                throw new AssertionError("dense switch used lookupswitch");
        }
        check(table != null, "dense switch compiles to tableswitch");
        check(table.lowValue() == 0 && table.highValue() == 3,
                "tableswitch covers low=0 high=3 (got " + table.lowValue()
                        + ".." + table.highValue() + ")");
        List<Integer> denseKeys = new ArrayList<>();
        for (SwitchCase sc : table.cases()) denseKeys.add(sc.caseValue());
        check(denseKeys.equals(List.of(0, 1, 2, 3)),
                "tableswitch cases 0..3 (got " + denseKeys + ")");

        LookupSwitchInstruction lookup = null;
        for (CodeElement ce : codeOf(cm, "sparse")) {
            if (ce instanceof LookupSwitchInstruction ls) lookup = ls;
            if (ce instanceof TableSwitchInstruction)
                throw new AssertionError("sparse switch used tableswitch");
        }
        check(lookup != null, "sparse switch compiles to lookupswitch");
        List<Integer> sparseKeys = new ArrayList<>();
        for (SwitchCase sc : lookup.cases()) sparseKeys.add(sc.caseValue());
        check(sparseKeys.size() == 3 && sparseKeys.get(0) == 1
                && sparseKeys.get(1) == 1000 && sparseKeys.get(2) == 100000,
                "lookupswitch keys strictly increasing 1 < 1000 < 100000 (got "
                        + sparseKeys + ")");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
