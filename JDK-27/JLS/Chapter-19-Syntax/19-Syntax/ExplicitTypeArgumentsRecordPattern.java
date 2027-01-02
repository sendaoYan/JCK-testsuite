/*
 * @test
 * @summary JLS 19 (RecordPattern): a record pattern is a ReferenceType
 *          followed by a component pattern list, so explicit type arguments
 *          may be given; with unbounded wildcards the pattern matches a value
 *          of the generic record type, and with concrete type arguments it
 *          matches the same parameterization.
 * @run main ExplicitTypeArgumentsRecordPattern
 */

public class ExplicitTypeArgumentsRecordPattern {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    record Pair<A, B>(A a, B b) {}

    public static void main(String[] args) {
        Object o = new Pair<String, String>("x", "y");
        if (o instanceof Pair<?, ?>(var a, var b)) {
            check("x".equals(a) && "y".equals(b),
                  "Pair<?,?> explicit wildcard type arguments");
        } else {
            throw new AssertionError("no Pair<?,?> match");
        }
        Pair<String, String> p = new Pair<>("p", "q");
        if (p instanceof Pair<String, String>(var a2, var b2)) {
            check("p".equals(a2) && "q".equals(b2),
                  "Pair<String,String> explicit type arguments");
        } else {
            throw new AssertionError("no Pair<String,String> match");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
