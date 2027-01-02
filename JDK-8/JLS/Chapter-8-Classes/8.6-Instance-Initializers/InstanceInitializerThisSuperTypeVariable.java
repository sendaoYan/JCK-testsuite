/*
 * @test
 * @summary JLS 8.6 (Java SE 8): an instance initializer is permitted to refer to
 *          the current object via this, to use super, and to use type variables
 *          in scope.
 * @run main InstanceInitializerThisSuperTypeVariable
 */

public class InstanceInitializerThisSuperTypeVariable {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder<T> {
        T value;
        int selfHash;
        int superHash;
        {
            T t = null;              // type variable in scope
            value = t;
            selfHash = this.hashCode();
            superHash = super.hashCode();
        }
    }

    public static void main(String[] args) {
        Holder<String> h = new Holder<String>();
        check(h.value == null, "type variable usable in instance initializer");
        check(h.selfHash == h.hashCode(), "this refers to the object being initialized");
        check(h.superHash == h.hashCode(), "super is permitted in an instance initializer");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
