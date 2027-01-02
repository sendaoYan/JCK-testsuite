/*
 * @test
 * @summary JLS 8.1.2 (Example 8.1.2-2): nested generic classes; the inner
 *          class Zipper<S> of Seq<T> is parameterized by both T and S and can
 *          be created with tail.new Zipper<S>() to zip two sequences into a
 *          sequence of Pair<T,S>.
 * @run main NestedGenericClassesExample
 */

class Seq<T> {
    T      head;
    Seq<T> tail;
    Seq() { this(null, null); }
    Seq(T head, Seq<T> tail) {
        this.head = head;
        this.tail = tail;
    }
    boolean isEmpty() { return tail == null; }
    class Zipper<S> {
        Seq<Pair<T,S>> zip(Seq<S> that) {
            if (isEmpty() || that.isEmpty()) {
                return new Seq<Pair<T,S>>();
            } else {
                Seq<T>.Zipper<S> tailZipper =
                    tail.new Zipper<S>();
                return new Seq<Pair<T,S>>(
                    new Pair<T,S>(head, that.head),
                    tailZipper.zip(that.tail));
            }
        }
    }
}

class Pair<T, S> {
    T fst; S snd;
    Pair(T f, S s) { fst = f; snd = s; }
}

public class NestedGenericClassesExample {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        Seq<String> strs =
            new Seq<String>(
                "a",
                new Seq<String>("b",
                                new Seq<String>()));
        Seq<Number> nums =
            new Seq<Number>(
                Integer.valueOf(1),
                new Seq<Number>(Double.valueOf(1.5),
                                new Seq<Number>()));
        Seq<String>.Zipper<Number> zipper =
            strs.new Zipper<Number>();
        Seq<Pair<String,Number>> combined =
            zipper.zip(nums);

        check(combined.head.fst.equals("a") && combined.head.snd.intValue() == 1,
              "first pair is (a, 1)");
        check(combined.tail.head.fst.equals("b")
                && combined.tail.head.snd.doubleValue() == 1.5,
              "second pair is (b, 1.5)");
        check(combined.tail.tail.isEmpty(), "zipped sequence ends");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
