/*
 * @test
 * @summary JVMS 3.9: the compiler emits newarray/anewarray/multianewarray (with
 *          a dimensions operand) for array creation and arraylength for length
 *          reads; a primitive array is defaulted to zero, a reference array to
 *          null, and an array keeps its component type at run time (JLS 10.7
 *          array clone is checked as well).
 * @run main ArrayCreationAndClone
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeKind;
import java.lang.classfile.instruction.ArrayLoadInstruction;
import java.lang.classfile.instruction.ArrayStoreInstruction;
import java.lang.classfile.instruction.NewMultiArrayInstruction;
import java.lang.classfile.instruction.NewPrimitiveArrayInstruction;
import java.lang.classfile.instruction.NewReferenceArrayInstruction;

public class ArrayCreationAndClone {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        int[] p = new int[3];
        check(p.length == 3, "primitive array length");
        check(p[0] == 0 && p[2] == 0, "primitive array elements default to zero");

        String[] r = new String[2];
        check(r[0] == null && r[1] == null, "reference array elements default to null");

        int[][] multi = new int[2][3];
        check(multi.length == 2 && multi[0].length == 3 && multi[1].length == 3,
                "multianewarray creates the declared rectangular shape");

        Object[] oa = new String[1];
        check(oa.getClass() == String[].class,
                "array runtime type preserves the component type");

        int[] src = {1, 2, 3};
        int[] cp = src.clone();
        check(cp != src && cp.length == 3 && cp[0] == 1 && cp[2] == 3,
                "array clone produces a distinct, equal shallow copy");

        // Verify the bytecode instructions required by JVMS 3.9.
        byte[] b;
        try (InputStream in = ArrayCreationAndClone.class
                .getResourceAsStream("ArrayCreationAndClone.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);
        boolean newarrayInt = false;
        boolean anewarrayString = false;
        boolean multianewarray2 = false;
        boolean arraylength = false;
        boolean iaload = false;
        boolean iastore = false;
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals("main")) continue;
            CodeModel code = mm.code().orElseThrow();
            for (CodeElement ce : code) {
                if (ce instanceof NewPrimitiveArrayInstruction np
                        && np.typeKind() == TypeKind.INT) {
                    newarrayInt = true;
                }
                if (ce instanceof NewReferenceArrayInstruction nr
                        && nr.componentType().asInternalName().equals("java/lang/String")) {
                    anewarrayString = true;
                }
                if (ce instanceof NewMultiArrayInstruction nm
                        && nm.dimensions() == 2
                        && nm.arrayType().asInternalName().equals("[[I")) {
                    multianewarray2 = true;
                }
                if (ce instanceof Instruction ins && ins.opcode() == Opcode.ARRAYLENGTH)
                    arraylength = true;
                if (ce instanceof ArrayLoadInstruction al
                        && al.opcode() == Opcode.IALOAD) iaload = true;
                if (ce instanceof ArrayStoreInstruction as
                        && as.opcode() == Opcode.IASTORE) iastore = true;
            }
        }
        check(newarrayInt, "new int[n] compiles to newarray INT");
        check(anewarrayString, "new String[n] compiles to anewarray java/lang/String");
        check(multianewarray2,
                "new int[2][3] compiles to multianewarray [[I with dimensions=2");
        check(arraylength, "array length access compiles to arraylength");
        check(iaload, "int array read compiles to iaload");
        check(iastore, "int array write compiles to iastore");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
