/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): let D be a generic class declaration in C;
 *          then the type of D in C<T1,...,Tn> has all type arguments as
 *          unbounded wildcards (capture conversion is applied when accessing
 *          members), so Outer<String>.Inner<?> accepts Inner<String> and
 *          Inner<Integer> instances.
 * @run main NestedTypeInParameterizedType
 */

class Outer<T> {
    class Inner<U> {
        U u;
        Inner(U u) { this.u = u; }
    }
}

public class NestedTypeInParameterizedType {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Outer<String> o = new Outer<String>();
        Outer<String>.Inner<?> a = o.new Inner<String>("x");
        Outer<String>.Inner<?> b = o.new Inner<Integer>(Integer.valueOf(42));
        Object ua = a.u;
        Object ub = b.u;
        check("x".equals(ua), "Inner<String> value through wildcard member type");
        check(Integer.valueOf(42).equals(ub), "Inner<Integer> value through wildcard member type");
        check(a.getClass() == b.getClass(), "one erased runtime class for Inner<?>");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
