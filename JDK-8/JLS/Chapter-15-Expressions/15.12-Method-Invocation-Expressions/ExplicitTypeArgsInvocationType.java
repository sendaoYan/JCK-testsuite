/*
 * @test
 * @summary JLS 15.12.2.6 (Java SE 8): with explicit type arguments the
 *          invocation type is obtained by applying the substitution
 *          [P1:=T1, ..., Pp:=Tp] to the method's type; without explicit type
 *          arguments a generic method's invocation type is inferred as
 *          specified in 18.5.2.
 * @run main ExplicitTypeArgsInvocationType
 */

import java.util.Collections;
import java.util.List;

public class ExplicitTypeArgsInvocationType {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> T id(T x) { return x; }

    static <T> List<T> wrap(T x) { return Collections.singletonList(x); }

    public static void main(String[] args) {
        List<String> l = Collections.<String>emptyList();
        check(l.isEmpty(), "explicit type argument yields invocation type List<String>");

        List<String> ls = Collections.<String>singletonList("a");
        String s = ls.get(0);   // compile-time type String, not Object
        check("a".equals(s), "explicit type argument substituted into the return type");

        String r = ExplicitTypeArgsInvocationType.<String>id("hi");
        check("hi".equals(r), "explicit type argument to a generic method");

        List<String> inferred = wrap("x");   // inferred per 18.5.2
        String e = inferred.get(0);          // compile-time type String
        check("x".equals(e) && inferred.size() == 1, "inferred invocation type is List<String>");

        List<Integer> ints = Collections.<Integer>singletonList(42);
        Integer i = ints.get(0);
        check(i == 42, "Integer substitution");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
