/*
 * @test
 * @summary JLS 4.5: type arguments within the declared bound make a
 *          parameterized type well-formed; wildcards are checked after
 *          capture conversion (Seq<? extends Number>, Seq<? super Integer>).
 * @run main BoundedParameterizedTypes
 */

class Seq<T extends Number> {
    T head;
    Seq(T h) { head = h; }
}

public class BoundedParameterizedTypes {
    public static void main(String[] args) {
        Seq<Integer> si = new Seq<Integer>(1);
        if (si.head != 1) throw new AssertionError("Seq<Integer>");

        Seq<? extends Number> upper = si;
        if (upper.head.intValue() != 1) throw new AssertionError("Seq<? extends Number>");

        Seq<? super Integer> lower = new Seq<Number>(2.5);
        if (lower.head.doubleValue() != 2.5) throw new AssertionError("Seq<? super Integer>");

        System.out.println("PASS");
    }
}
