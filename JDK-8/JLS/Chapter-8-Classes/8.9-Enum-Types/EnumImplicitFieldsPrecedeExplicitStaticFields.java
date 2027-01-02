/*
 * @test
 * @summary JLS 8.9.3 (Java SE 8): the implicitly declared fields corresponding
 *          to enum constants are declared before any static fields explicitly
 *          declared in the enum body, so they are initialized first.
 * @run main EnumImplicitFieldsPrecedeExplicitStaticFields
 */

public class EnumImplicitFieldsPrecedeExplicitStaticFields {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum Ord {
        A, B;
        static final int ORDINAL_OF_A = A.ordinal();
        static final int COUNT = values().length;
        static final Ord FIRST = A;
    }

    public static void main(String[] args) {
        // If explicit static fields were initialized before the implicit
        // constant fields, reading A in these initializers would observe null.
        check(Ord.ORDINAL_OF_A == 0, "constant field A initialized before explicit static field");
        check(Ord.COUNT == 2, "values() available while initializing explicit static field");
        check(Ord.FIRST == Ord.A, "constant field A already initialized");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
