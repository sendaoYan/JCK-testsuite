/*
 * @test
 * @summary JLS 18.5.2 (Java SE 8): when the return type R theta of a poly
 *          method invocation is a parameterized type with a wildcard type
 *          argument, fresh inference variables and a capture bound are used;
 *          nested generic method invocations are poly expressions whose bounds
 *          are lifted into the outer invocation (ArrayList<>(emptyList()),
 *          ProcessBuilder(emptyList())); parenthesized and conditional poly
 *          expressions propagate constraints to their operands; if unchecked
 *          conversion was needed the invocation's return type is the erasure
 *          of the declared return type.
 * @run main NestedPolyAndWildcardInference
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class NestedPolyAndWildcardInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static <T> List<T> singleton(T a) {
        return Collections.singletonList(a);
    }

    static <T> T pick(boolean flag, T a, T b) {
        return flag ? a : b;
    }

    static <T> List<T> id(List<T> l) {
        return l;
    }

    public static void main(String[] args) {
        // Nested generic method invocation as constructor argument.
        List<String> ls = new ArrayList<>(Collections.emptyList());
        ls.add("a");
        check(ls.size() == 1 && "a".equals(ls.get(0)), "nested emptyList infers T=String");

        // JLS 18.5.2 example: ProcessBuilder expects List<String>.
        ProcessBuilder pb = new ProcessBuilder(Collections.emptyList());
        check(pb.command().isEmpty(), "ProcessBuilder(emptyList()) infers List<String>");

        // Wildcard type argument in the return type: fresh beta + capture.
        List<?> wild = new ArrayList<>(Arrays.asList(1));
        check(wild.size() == 1 && Integer.valueOf(1).equals(wild.get(0)),
                "wildcard R theta capture with Arrays.asList(1)");

        List<?> w2 = new ArrayList<>(wild);
        check(w2.size() == 1 && Integer.valueOf(1).equals(w2.get(0)),
                "diamond with wildcard argument infers via capture");

        // Conditional poly expressions: both operands constrained by target.
        boolean flag = true;
        List<String> l = flag ? singleton("a") : singleton("b");
        check("a".equals(l.get(0)), "conditional poly true branch");
        flag = false;
        List<String> l2 = flag ? singleton("a") : singleton("b");
        check("b".equals(l2.get(0)), "conditional poly false branch");

        // Parenthesized poly expression.
        List<String> p = (singleton("c"));
        check("c".equals(p.get(0)), "parenthesized poly expression");

        // Conditional poly expressions as arguments of a generic invocation.
        List<String> chosen = pick(true, singleton("x"), singleton("y"));
        check("x".equals(chosen.get(0)), "conditional poly argument true");
        chosen = pick(false, singleton("x"), singleton("y"));
        check("y".equals(chosen.get(0)), "conditional poly argument false");

        // Unchecked conversion: the invocation type's return type is erased.
        @SuppressWarnings("rawtypes")
        List raw = new ArrayList();
        raw.add("r");
        List<?> viaRaw = id(raw);
        check(viaRaw.size() == 1 && "r".equals(viaRaw.get(0)),
                "unchecked conversion returns erased List");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
