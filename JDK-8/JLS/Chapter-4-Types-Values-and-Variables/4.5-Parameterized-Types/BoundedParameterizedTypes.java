/*
 * @test
 * @summary JLS 4.5 (Java SE 8): type arguments within the declared bound make
 *          a parameterized type well-formed; wildcards are checked after
 *          capture conversion (Seq<? extends Number>, Seq<? super Integer>).
 * @run main BoundedParameterizedTypes
 */

class Seq<T extends Number> {
    T head;
    Seq(T h) { head = h; }
}

class Wrap<E> {
    E value;
    Wrap(E v) { value = v; }
}

public class BoundedParameterizedTypes {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Seq<Integer> si = new Seq<Integer>(1);
        check(si.head == 1, "Seq<Integer>");
        Wrap<Wrap<String>> nested = new Wrap<Wrap<String>>(new Wrap<String>("x"));
        check("x".equals(nested.value.value), "nested parameterized type");

        Seq<? extends Number> upper = si;
        check(upper.head.intValue() == 1, "Seq<? extends Number>");

        Seq<? super Integer> lower = new Seq<Number>(2.5);
        check(lower.head.doubleValue() == 2.5, "Seq<? super Integer>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
