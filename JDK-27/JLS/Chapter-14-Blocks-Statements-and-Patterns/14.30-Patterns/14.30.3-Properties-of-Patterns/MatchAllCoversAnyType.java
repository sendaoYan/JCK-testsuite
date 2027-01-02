/*
 * @test
 * @summary JLS 14.30.3: a match-all pattern is applicable at every type and
 *          unconditional for every type; a record pattern R(_) covers R because
 *          its match-all component covers the component type.
 * @run main MatchAllCoversAnyType
 */

public class MatchAllCoversAnyType {
    record R(Number n) { }

    static int f(R r) {
        return switch (r) {
            case R(_) -> 1;
        };
    }

    public static void main(String[] args) {
        if (f(new R(1)) != 1) throw new AssertionError("R(1)");
        if (f(new R(null)) != 1) throw new AssertionError("R(null)");
        System.out.println("PASS");
    }
}
