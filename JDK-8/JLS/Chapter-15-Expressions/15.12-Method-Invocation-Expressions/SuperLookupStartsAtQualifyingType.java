/*
 * @test
 * @summary JLS 15.12.4.4 (Java SE 8): for a super invocation the dynamic
 *          method lookup starts at the qualifying type, not at the run-time
 *          class, so super.s() selects the superclass method, not the
 *          overriding method of the run-time class.
 * @run main SuperLookupStartsAtQualifyingType
 */

public class SuperLookupStartsAtQualifyingType {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class T1 {
        String s() { return "1"; }
    }

    static class T2 extends T1 {
        String s() { return "2"; }
    }

    static class T3 extends T2 {
        String s() { return super.s() + "3"; }
    }

    public static void main(String[] args) {
        check("23".equals(new T3().s()), "super.s() in T3 resolves to T2.s()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
