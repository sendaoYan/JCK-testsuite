/*
 * @test
 * @summary JVMS 4.11 / 4.7.3: max_stack is a u2 field so 65535 values is the
 *          legal upper bound, with long/double contributing two units.  A
 *          method that pushes 32767 lconst_0 (65534 units) plus one iconst_1
 *          reaches operand-stack depth 65535 and executes; pushing one more
 *          unit (65536) with max_stack 65535 is rejected with VerifyError.
 *          Because code_length is also bounded by 65535, a method that pushes
 *          AND pops all 65535 units would need 65536 bytes; the pop-all case
 *          is therefore exercised at depth 65533 with code length exactly
 *          65535 (32766 lconst_0, iconst_1, pop, 32766 pop2, return).
 *          Complements StackAndLocalsTest.
 * @compile ../4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main StackDepthPopTest
 */

public class StackDepthPopTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class Loader extends ClassLoader {
        Loader() { super(StackDepthPopTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    // Pushes 65535 units (32767 lconst_0 + iconst_1) and returns the int.
    static byte[] buildMaxDepth(String name, boolean overflow) {
        int nLong = 32767;
        byte[] code = new byte[nLong + (overflow ? 3 : 2)];
        int p = 0;
        for (int i = 0; i < nLong; i++) code[p++] = 0x09;   // lconst_0 (2 units)
        code[p++] = 0x04;                                    // iconst_1 (1 unit)
        if (overflow) code[p++] = 0x04;                      // second iconst_1 -> 65536 units
        code[p++] = (byte) 0xac;                             // ireturn
        ClassFileBuilder b = new ClassFileBuilder(name);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()I")
         .codeBytes(65535, 0, code);
        return b.build();
    }

    // Pushes 65533 units and pops them all; code length is exactly 65535.
    static byte[] buildPopAll(String name) {
        int nLong = 32766;
        byte[] code = new byte[nLong + 1 + 1 + nLong + 1];
        int p = 0;
        for (int i = 0; i < nLong; i++) code[p++] = 0x09;   // lconst_0
        code[p++] = 0x04;                                    // iconst_1 -> 65533 units
        code[p++] = 0x57;                                    // pop top int
        for (int i = 0; i < nLong; i++) code[p++] = 0x58;   // pop2 each long
        code[p++] = (byte) 0xb1;                             // return
        if (code.length != 65535) throw new AssertionError("code length " + code.length);
        ClassFileBuilder b = new ClassFileBuilder(name);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "m", "()V")
         .codeBytes(65533, 0, code);
        return b.build();
    }

    public static void main(String[] args) throws Exception {
        Class<?> max = new Loader().def("StackDepthMax", buildMaxDepth("StackDepthMax", false));
        check((Integer) max.getMethod("m").invoke(null) == 1,
                "depth 65535 (32767 longs + 1 int) with max_stack 65535 executes");

        Class<?> pop = new Loader().def("StackDepthPopAll", buildPopAll("StackDepthPopAll"));
        check(pop.getMethod("m").invoke(null) == null,
                "code_length 65535 method pushing/popping 65533 units executes");

        try {
            Loader l = new Loader();
            l.def("StackDepthOver", buildMaxDepth("StackDepthOver", true));
            Class.forName("StackDepthOver", true, l);
            throw new AssertionError("depth 65536 with max_stack 65535 not rejected");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError("expected VerifyError, got " + t, t);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
