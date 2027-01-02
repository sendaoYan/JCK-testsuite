/*
 * @test
 * @summary JLS 9.2 (Java SE 8): if an interface has no direct superinterfaces,
 *          it implicitly declares a public abstract member method
 *          corresponding to each public instance method of Object, so those
 *          methods can be invoked through an interface reference.
 * @run main InterfaceImplicitlyDeclaresObjectMethods
 */

public class InterfaceImplicitlyDeclaresObjectMethods {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {}

    static class Impl implements I {
        public String toString() { return "impl"; }
        public int hashCode() { return 7; }
        public boolean equals(Object o) { return o instanceof Impl; }
    }

    public static void main(String[] args) throws Exception {
        I x = new Impl();
        check(x.toString().equals("impl"), "toString via interface reference");
        check(x.hashCode() == 7, "hashCode via interface reference");
        check(x.equals(new Impl()), "equals via interface reference");
        check(x.getClass() == Impl.class, "getClass via interface reference");
        synchronized (x) {
            x.notify();   // notify is a public Object method implicitly declared by I
        }
        passed++;
        System.out.println("PASS (" + passed + " assertions)");
    }
}
