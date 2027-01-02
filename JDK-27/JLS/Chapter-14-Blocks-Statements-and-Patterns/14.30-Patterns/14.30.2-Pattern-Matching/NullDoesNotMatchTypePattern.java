/*
 * @test
 * @summary JLS 14.30.2: the null reference matches a type pattern only if the
 *          type pattern is null-matching; a nested String type pattern for an
 *          Object component is not null-matching.
 * @run main NullDoesNotMatchTypePattern
 */

public class NullDoesNotMatchTypePattern {
    record NullBox(Object value) { }

    public static void main(String[] args) {
        Object box = new NullBox(null);
        if (box instanceof NullBox(String s))
            throw new AssertionError("null matched a non-null-matching type pattern");
        System.out.println("PASS");
    }
}
