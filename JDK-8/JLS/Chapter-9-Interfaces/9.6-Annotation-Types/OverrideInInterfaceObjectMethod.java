/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): an interface implicitly declares public
 *          abstract members corresponding to the public methods of Object, so
 *          Override is legal on such declarations in an interface.
 * @run main OverrideInInterfaceObjectMethod
 */

public class OverrideInInterfaceObjectMethod {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Bar {
        @Override int hashCode();
        @Override String toString();
        @Override boolean equals(Object other);
    }

    static class Impl implements Bar {
        public int hashCode() { return 7; }
        public String toString() { return "impl"; }
        public boolean equals(Object other) { return other instanceof Impl; }
    }

    public static void main(String[] args) {
        Bar b = new Impl();
        check(b.hashCode() == 7, "hashCode");
        check(b.toString().equals("impl"), "toString");
        check(b.equals(new Impl()), "equals");
        check(!b.equals("x"), "equals returns false for other type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
