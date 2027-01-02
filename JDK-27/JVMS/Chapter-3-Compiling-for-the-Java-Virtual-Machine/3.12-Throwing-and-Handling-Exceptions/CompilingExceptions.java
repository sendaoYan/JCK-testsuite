/*
 * @test
 * @summary JVMS 3.12: throw compiles to new/dup/invokespecial <init>/athrow;
 *          catch clauses compile to exception table entries in source order
 *          (nested catches have overlapping ranges); the JVM selects the first
 *          matching table entry (verified with a hand-written out-of-order
 *          table), and an unmatched exception propagates to the invoker.
 * @compile OutOfOrderExceptionTable.jasm
 * @run main CompilingExceptions
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.Label;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.ExceptionCatch;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.classfile.instruction.LabelTarget;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompilingExceptions {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class TestExc extends RuntimeException { }
    static class TestExc1 extends RuntimeException { }
    static class TestExc2 extends RuntimeException { }

    static int cantBeZero(int i) {
        if (i == 0) throw new TestExc();
        return i;
    }

    static int catchOne(boolean fail) {
        try {
            if (fail) throw new TestExc();
            return 0;
        } catch (TestExc e) {
            return 1;
        }
    }

    static int catchTwo(int which) {
        try {
            if (which == 1) throw new TestExc1();
            if (which == 2) throw new TestExc2();
            return 0;
        } catch (TestExc1 e) {
            return 1;
        } catch (TestExc2 e) {
            return 2;
        }
    }

    static int nestedCatch(int which) {
        try {
            try {
                if (which == 1) throw new TestExc1();
                if (which == 2) throw new TestExc2();
                return 0;
            } catch (TestExc1 e) {
                return 1;
            }
        } catch (TestExc2 e) {
            return 2;
        }
    }

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name))
                return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    static String catchName(ExceptionCatch ec) {
        return ec.catchType().orElseThrow(
                () -> new AssertionError("catch-all entry has no class type")).asInternalName();
    }

    static Map<Label, Integer> labelPositions(CodeModel code) {
        Map<Label, Integer> pos = new HashMap<>();
        int idx = 0;
        for (CodeElement ce : code) {
            if (ce instanceof LabelTarget lt) pos.put(lt.label(), idx);
            else if (ce instanceof Instruction) idx++;
        }
        return pos;
    }

    public static void main(String[] args) throws Exception {
        // Java-level behavior: exact match, subclass match, propagation.
        check(catchOne(false) == 0, "no exception returns normally");
        check(catchOne(true) == 1, "exact type match");

        try {
            throw new NumberFormatException();
        } catch (IllegalArgumentException e) { /* matched by subclass */ }

        boolean propagated = false;
        try {
            try {
                throw new RuntimeException();
            } catch (IllegalArgumentException e) {
                throw new AssertionError("should not match");
            }
        } catch (RuntimeException e) {
            propagated = true;
        }
        check(propagated, "unmatched exception propagates to outer catch");

        check(catchTwo(1) == 1, "catchTwo selects first catch");
        check(catchTwo(2) == 2, "catchTwo selects second catch");
        check(catchTwo(0) == 0, "catchTwo normal completion");
        check(nestedCatch(1) == 1, "nestedCatch inner handler");
        check(nestedCatch(2) == 2, "nestedCatch outer handler");
        check(nestedCatch(0) == 0, "nestedCatch normal completion");

        // Bytecode: throw compiles to new/dup/invokespecial <init>/athrow.
        byte[] b;
        try (InputStream in = CompilingExceptions.class
                .getResourceAsStream("CompilingExceptions.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);

        CodeModel cant = codeOf(cm, "cantBeZero");
        boolean sawNew = false, sawDup = false, sawInit = false, sawAthrow = false;
        for (CodeElement ce : cant) {
            if (!(ce instanceof Instruction ins)) continue;
            if (ins.opcode() == Opcode.NEW) sawNew = true;
            if (ins.opcode() == Opcode.DUP) sawDup = true;
            if (ins.opcode() == Opcode.ATHROW) sawAthrow = true;
            if (ce instanceof InvokeInstruction inv
                    && inv.opcode() == Opcode.INVOKESPECIAL
                    && inv.name().stringValue().equals("<init>")
                    && inv.owner().asInternalName().equals("CompilingExceptions$TestExc")) {
                sawInit = true;
            }
        }
        check(sawNew && sawDup && sawInit && sawAthrow,
                "throw compiles to new dup invokespecial <init> athrow");

        String exc = "CompilingExceptions$TestExc";
        String exc1 = "CompilingExceptions$TestExc1";
        String exc2 = "CompilingExceptions$TestExc2";

        List<ExceptionCatch> one = codeOf(cm, "catchOne").exceptionHandlers();
        check(one.size() == 1, "catchOne has exactly 1 exception table entry");
        check(catchName(one.get(0)).equals(exc),
                "catchOne entry catches TestExc (got " + catchName(one.get(0)) + ")");

        List<ExceptionCatch> two = codeOf(cm, "catchTwo").exceptionHandlers();
        check(two.size() == 2, "catchTwo has exactly 2 exception table entries");
        check(catchName(two.get(0)).equals(exc1) && catchName(two.get(1)).equals(exc2),
                "catchTwo entries are in source order TestExc1 then TestExc2 (got "
                        + catchName(two.get(0)) + ", " + catchName(two.get(1)) + ")");

        CodeModel nested = codeOf(cm, "nestedCatch");
        List<ExceptionCatch> ne = nested.exceptionHandlers();
        check(ne.size() >= 2, "nestedCatch has at least 2 exception table entries (got "
                + ne.size() + ")");
        check(catchName(ne.get(0)).equals(exc1),
                "nestedCatch innermost entry catches TestExc1 first (got "
                        + catchName(ne.get(0)) + ")");
        Map<Label, Integer> pos = labelPositions(nested);
        int innerStart = pos.getOrDefault(ne.get(0).tryStart(), -1);
        int innerEnd = pos.getOrDefault(ne.get(0).tryEnd(), -1);
        int innerHandler = pos.getOrDefault(ne.get(0).handler(), -1);
        check(innerStart >= 0 && innerEnd > innerStart,
                "inner catch range is non-empty [" + innerStart + "," + innerEnd + ")");
        check(innerHandler >= innerEnd,
                "inner handler lies after the inner try range (handler="
                        + innerHandler + ", end=" + innerEnd + ")");
        boolean outerCoversTry = false;
        boolean outerCoversInnerHandler = false;
        for (int i = 1; i < ne.size(); i++) {
            ExceptionCatch ec = ne.get(i);
            check(catchName(ec).equals(exc2),
                    "nestedCatch outer entry " + i + " catches TestExc2 (got "
                            + catchName(ec) + ")");
            int s = pos.getOrDefault(ec.tryStart(), -1);
            int e = pos.getOrDefault(ec.tryEnd(), -1);
            check(s >= 0 && e > s,
                    "outer catch range " + i + " is non-empty [" + s + "," + e + ")");
            if (s == innerStart && e >= innerEnd) outerCoversTry = true;
            if (s <= innerHandler && e > innerHandler) outerCoversInnerHandler = true;
        }
        check(outerCoversTry,
                "outer TestExc2 entry covers the inner try range");
        check(outerCoversInnerHandler,
                "outer TestExc2 entry covers the inner catch handler");

        // Hand-written jasm class: the JVM selects the first matching entry in
        // exception table order, not the most specific handler.
        check(OutOfOrderExceptionTable.superFirst() == 1,
                "superclass entry first: first matching entry is selected");
        check(OutOfOrderExceptionTable.subFirst() == 2,
                "subclass entry first: first matching entry is selected");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
