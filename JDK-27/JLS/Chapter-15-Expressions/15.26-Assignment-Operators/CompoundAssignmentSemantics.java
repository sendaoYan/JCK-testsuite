/*
 * @test
 * @summary JLS 15.26.2: E1 op= E2 is equivalent to E1 = (T)((E1) op (E2))
 *          except that E1 is evaluated only once. This covers the implicit
 *          narrowing cast, saving the left-hand value before evaluating the
 *          right-hand side (Example 15.26.2-2), no assignment when the binary
 *          operation throws, boxing, String +=, right associativity of =,
 *          and single evaluation of the left-hand operand.
 * @run main CompoundAssignmentSemantics
 */

public class CompoundAssignmentSemantics {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int indexEvaluations;
    static int idx() { indexEvaluations++; return 0; }

    public static void main(String[] args) {
        // implicit cast: short x = 3; x += 4.6 -> (short)(3 + 4.6) = 7
        short x = 3;
        x += 4.6;
        check(x == 7, "short x = 3; x += 4.6 gives 7");

        // Example 15.26.2-2: left-hand value saved before RHS
        int k = 1;
        int[] a = { 1 };
        k += (k = 4) * (k + 2);
        a[0] += (a[0] = 4) * (a[0] + 2);
        check(k == 25 && a[0] == 25, "saved left-hand value gives 25");

        // binary operation throws -> no assignment
        int z = 5;
        try {
            z /= 0;
            throw new AssertionError("expected ArithmeticException");
        } catch (ArithmeticException e) {
            check(z == 5, "failed binary operation does not assign");
        }

        // boxing and String concatenation
        Integer b = 1;
        b += 1;
        check(b == 2, "Integer += unboxes and reboxes");
        String s = "a";
        s += "b";
        check(s.equals("ab"), "String += concatenates");

        // right associativity of simple assignment
        int q1, q2, q3;
        q1 = q2 = q3 = 9;
        check(q1 == 9 && q2 == 9 && q3 == 9, "q1 = q2 = q3 = 9");

        // E1 evaluated only once
        int[] arr = { 10 };
        indexEvaluations = 0;
        arr[idx()] += 5;
        check(indexEvaluations == 1 && arr[0] == 15,
                "left-hand operand evaluated only once");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
