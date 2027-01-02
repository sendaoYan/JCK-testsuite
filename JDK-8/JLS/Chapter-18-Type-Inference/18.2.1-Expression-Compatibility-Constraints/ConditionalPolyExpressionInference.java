/*
 * @test
 * @summary JLS 18.2.1 (Java SE 8): a conditional expression is a poly
 *          expression; the constraint <e1 ? e2 : e3 -> T> reduces to the two
 *          constraint formulas <e2 -> T> and <e3 -> T>, so both operands are
 *          constrained by the target type and the generic method invocations
 *          in each operand are inferred accordingly.
 * @run main ConditionalPolyExpressionInference
 */

import java.util.Collections;
import java.util.List;

public class ConditionalPolyExpressionInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static <T> List<T> singleton(T a) {
        return Collections.singletonList(a);
    }

    static List<String> choose(boolean flag) {
        return flag ? singleton("a") : singleton("b");
    }

    public static void main(String[] args) {
        List<String> l1 = choose(true);
        check("a".equals(l1.get(0)), "conditional poly true branch infers T=String");

        List<String> l2 = choose(false);
        check("b".equals(l2.get(0)), "conditional poly false branch infers T=String");

        boolean flag = true;
        List<String> l3 = flag ? (flag ? singleton("x") : singleton("y")) : singleton("z");
        check("x".equals(l3.get(0)), "nested conditional poly infers T=String");

        flag = false;
        List<String> l4 = flag ? (flag ? singleton("x") : singleton("y")) : singleton("z");
        check("z".equals(l4.get(0)), "nested conditional poly other branch infers T=String");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
