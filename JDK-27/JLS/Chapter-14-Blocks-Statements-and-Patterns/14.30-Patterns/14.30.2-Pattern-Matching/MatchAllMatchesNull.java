/*
 * @test
 * @summary JLS 14.30.2: every value, including the null reference, matches a
 *          match-all pattern.
 * @run main MatchAllMatchesNull
 */

public class MatchAllMatchesNull {
    record NullBox(Object value) { }
    record IntBox(int value) { }

    public static void main(String[] args) {
        Object nb = new NullBox(null);
        if (!(nb instanceof NullBox(_)))
            throw new AssertionError("match-all should match a null component");
        Object ib = new IntBox(5);
        if (!(ib instanceof IntBox(_)))
            throw new AssertionError("match-all should match a non-null component");
        if (!(new NullBox("x") instanceof NullBox(_)))
            throw new AssertionError("match-all should match any value");
        System.out.println("PASS");
    }
}
