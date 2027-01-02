/*
 * @test
 * @summary JLS 3.8: Unicode composite characters are different from their
 *          canonical equivalent decomposed characters in identifiers; LATIN
 *          CAPITAL LETTER A ACUTE (U+00C1) and LATIN CAPITAL LETTER A (U+0041)
 *          followed by NON-SPACING ACUTE (U+0301) are two distinct identifiers.
 * @run main CompositeIdentifierDistinct
 */
public class CompositeIdentifierDistinct {
    static int \u00c1 = 1;
    static int A\u0301 = 2;

    public static void main(String[] args) {
        if (\u00c1 != 1) throw new AssertionError("composite identifier value");
        if (A\u0301 != 2) throw new AssertionError("decomposed identifier value");
        System.out.println("PASS");
    }
}
