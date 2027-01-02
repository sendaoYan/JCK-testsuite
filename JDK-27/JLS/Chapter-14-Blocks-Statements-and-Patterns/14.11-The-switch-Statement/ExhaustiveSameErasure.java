/*
 * @test
 * @summary JLS 14.11.1.1: a set of case elements covers a type T if it covers a
 *          type U where T and U have the same erasure.
 * @run main ExhaustiveSameErasure
 */

import java.util.List;

public class ExhaustiveSameErasure {
    static int f(List<String> l) {
        return switch (l) {
            case List<?> x -> 1;
        };
    }

    public static void main(String[] args) {
        if (f(List.of("a")) != 1) throw new AssertionError("List<String>");
        System.out.println("PASS");
    }
}
