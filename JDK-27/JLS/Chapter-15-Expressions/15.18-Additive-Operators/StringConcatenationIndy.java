/*
 * @test
 * @summary JLS 15.18.1: string concatenation converts each operand to
 *          a String (null becomes "null", primitives are widened) and appends
 *          the pieces in order.  On JDK 27 javac implements non-constant
 *          concatenation with invokedynamic and a StringConcatFactory bootstrap
 *          method (JEP 280), checked from the compiled class file.
 * @run main StringConcatenationIndy
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.constantpool.InvokeDynamicEntry;
import java.lang.classfile.constantpool.MethodHandleEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.instruction.InvokeDynamicInstruction;

public class StringConcatenationIndy {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the concatenation is performed at
    // run time instead of being constant-folded by javac.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }
    static double fd(double x) { return x; }
    static char fc(char c) { return c; }
    static boolean fb(boolean b) { return b; }
    static String fs(String s) { return s; }

    static void checkClassFile() throws Exception {
        byte[] b;
        try (InputStream in = StringConcatenationIndy.class
                .getResourceAsStream("StringConcatenationIndy.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);

        boolean indyEntry = false;
        boolean concatFactory = false;
        for (PoolEntry e : cm.constantPool()) {
            if (e instanceof InvokeDynamicEntry) indyEntry = true;
            if (e instanceof MethodHandleEntry mh
                    && mh.reference().owner().asInternalName()
                            .equals("java/lang/invoke/StringConcatFactory")) {
                concatFactory = true;
            }
        }
        check(indyEntry, "constant pool contains CONSTANT_InvokeDynamic");
        check(concatFactory,
                "constant pool contains a MethodHandle to StringConcatFactory");

        int indySites = 0;
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals("main")) continue;
            CodeModel code = mm.code().orElseThrow();
            for (CodeElement ce : code) {
                if (ce instanceof InvokeDynamicInstruction) indySites++;
            }
        }
        check(indySites > 0, "main executes invokedynamic for string concatenation");
    }

    public static void main(String[] args) throws Exception {
        checkClassFile();

        check("x1".equals("x" + fi(1)), "int operand appends its decimal form");
        check("xtrue".equals("x" + fb(true)), "boolean operand appends true/false");
        check("xc".equals("x" + fc('c')), "char operand appends the character");
        check("x1".equals("x" + fl(1L)), "long operand appends its decimal form");
        check("x1.5".equals("x" + fd(1.5)), "double operand appends its decimal form");
        check("12".equals(fs("1") + fs("2")), "string operands concatenate");
        check("value=null".equals("value=" + fs(null)), "null operand becomes \"null\"");
        check("value=abc".equals("value=" + fs("abc")), "object operand uses toString()");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
