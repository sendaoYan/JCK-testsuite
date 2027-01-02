/*
 * @test
 * @summary JLS 14.30.2: a value matches a record pattern if it converts to the
 *          record type and every record component matches its corresponding
 *          component pattern; pattern variables are initialized only when all
 *          component patterns match.
 * @run main RecordPatternAllComponentsMatch
 */

public class RecordPatternAllComponentsMatch {
    record Pair(Object first, Object second) { }

    public static void main(String[] args) {
        Object match = new Pair("x", Integer.valueOf(1));
        if (match instanceof Pair(String s, Integer i)) {
            if (!"x".equals(s)) throw new AssertionError("s == " + s);
            if (i != 1) throw new AssertionError("i == " + i);
        } else {
            throw new AssertionError("all-matching components should match");
        }
        Object partial = new Pair("x", "y");
        if (partial instanceof Pair(String s2, Integer i2))
            throw new AssertionError("record pattern matched when a component did not");
        System.out.println("PASS");
    }
}
