/*
 * @test
 * @summary JLS 14.30.1: a record pattern may contain a match-all pattern, and
 *          a nested type pattern with var may appear directly in the component
 *          pattern list of a record pattern.
 * @run main RecordPatternConstraintsPositive
 */

public class RecordPatternConstraintsPositive {
    record R(int a, int b) { }
    record Box(Object o) { }

    public static void main(String[] args) {
        Object o = new R(1, 2);
        if (!(o instanceof R(int a, _))) throw new AssertionError("record pattern with match-all");
        if (!(o instanceof R(var x, var y)) || x != 1 || y != 2)
            throw new AssertionError("record pattern with nested var");
        Object b = new Box("hi");
        if (!(b instanceof Box(var v)) || !"hi".equals(v))
            throw new AssertionError("nested var in direct component list");
        System.out.println("PASS");
    }
}
