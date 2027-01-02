/*
 * @test
 * @summary JLS 18.2.2 (Java SE 8): if T is a parameterized type G<T1,...,Tn>
 *          and there is no type G<...> that is a supertype of S, but the raw
 *          type G is a supertype of S, the constraint <S -> T> reduces to
 *          true (an unchecked conversion). A raw ArrayList argument to
 *          <T> void accept(List<T>) and a raw List argument to
 *          <T> List<T> echo(List<T>) are therefore accepted, possibly with
 *          unchecked warnings.
 * @run main RawTypeCompatibilityInference
 */

import java.util.ArrayList;
import java.util.List;

public class RawTypeCompatibilityInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static List<?> accepted;

    static <T> void accept(List<T> l) {
        accepted = l;
    }

    static <T> List<T> echo(List<T> l) {
        return l;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        // Raw ArrayList passed to List<T>: raw G is a supertype of S.
        List raw = new ArrayList();
        raw.add("x");
        accept(raw);
        check(accepted == raw, "raw List accepted for parameterized List<T>");

        accept(new ArrayList());
        check(accepted instanceof ArrayList, "raw new ArrayList() accepted for List<T>");

        // Raw List argument to <T> List<T>: unchecked conversion applies and
        // the invocation type's return type is the erasure List.
        List<String> s = echo(raw);
        check(s == raw && "x".equals(s.get(0)), "raw List argument accepted by generic echo");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
