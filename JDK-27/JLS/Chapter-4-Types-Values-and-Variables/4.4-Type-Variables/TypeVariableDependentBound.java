/*
 * @test
 * @summary JLS 4.4: a bound may be a single type variable, so
 *          <T, U extends T> is well-formed.
 * @run main TypeVariableDependentBound
 */

public class TypeVariableDependentBound {
    static <T, U extends T> T first(U u) { return u; }

    public static void main(String[] args) {
        String s = first("x");
        if (!s.equals("x")) throw new AssertionError("dependent bound");
        System.out.println("PASS");
    }
}
