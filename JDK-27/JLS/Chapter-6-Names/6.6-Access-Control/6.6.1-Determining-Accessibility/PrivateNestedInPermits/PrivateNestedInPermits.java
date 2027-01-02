/*
 * @test
 * @summary JLS 6.6.1 (Java SE 27): access to a private member is permitted in
 *          the permits clause of the top level class that encloses the
 *          declaration of the member. Here Impl is a private nested class
 *          permitted by a sealed interface declared in the same top level class.
 * @run main PrivateNestedInPermits
 */

public class PrivateNestedInPermits {
    private static final class Impl implements Sealed {
        public int v() { return 42; }
    }

    private sealed interface Sealed permits Impl {
        int v();
    }

    static int checkAccess() {
        Sealed s = new Impl();
        return s.v();
    }

    public static void main(String[] args) {
        if (checkAccess() != 42) throw new AssertionError("private nested type in permits clause");
        System.out.println("PASS");
    }
}
