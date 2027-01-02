/*
 * @test
 * @summary JLS 14.11.1.1: a switch block over a record class is exhaustive when
 *          it contains a record pattern whose component patterns cover the
 *          corresponding record component types.
 * @run main ExhaustiveRecordPattern
 */

record TestRecord<X>(Object o, X x) { }

public class ExhaustiveRecordPattern {
    static int f(TestRecord<String> r) {
        return switch (r) {
            case TestRecord<String>(Object o, String s) -> 0;
        };
    }

    public static void main(String[] args) {
        if (f(new TestRecord<>("a", "b")) != 0) throw new AssertionError("record");
        System.out.println("PASS");
    }
}
