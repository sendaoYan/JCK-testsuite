/*
 * @test
 * @summary JLS 4.10.2 (Java SE 8): "A type variable is a direct supertype of
 *          its lower bound." Capture conversion of Box<? super Integer>
 *          creates a type variable whose lower bound is Integer, so an
 *          Integer argument may be passed to Box<? super Integer>.set.
 * @run main WildcardLowerBoundCaptureSupertype
 */

class Box<T> {
    T v;
    void set(T t) { v = t; }
    T get() { return v; }
}

public class WildcardLowerBoundCaptureSupertype {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Box<Number> nb = new Box<Number>();
        Box<? super Integer> b = nb;
        b.set(Integer.valueOf(5));
        check(Integer.valueOf(5).equals(nb.get()), "Integer is assignable to captured CAP");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
