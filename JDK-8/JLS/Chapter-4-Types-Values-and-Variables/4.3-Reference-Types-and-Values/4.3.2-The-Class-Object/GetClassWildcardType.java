/*
 * @test
 * @summary JLS 4.3.2 (Java SE 8): the type of getClass() is Class<? extends
 *          |T|>, so Class<? extends String> c = "x".getClass() is valid and
 *          the returned Class object is the run-time class.
 * @run main GetClassWildcardType
 */

public class GetClassWildcardType {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Class<? extends String> c = "x".getClass();
        check(c == String.class, "Class<? extends String> receiver");
        Number n = Integer.valueOf(1);
        Class<? extends Number> nc = n.getClass();
        check(nc == Integer.class, "erasure of T used for wildcard bound");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
