/*
 * @test
 * @summary JLS 3.8 (Java SE 8): two identifiers are the same only if they
 *          have the same Unicode character for each letter or digit;
 *          look-alike letters and canonically equivalent composed/decomposed
 *          sequences are different identifiers.
 * @run main IdentifierDistinctness
 */

public class IdentifierDistinctness {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    // LATIN CAPITAL LETTER A, GREEK CAPITAL LETTER ALPHA, CYRILLIC CAPITAL A.
    static int A = 1;
    static int \u0391 = 2;
    static int \u0430 = 3;

    // LATIN CAPITAL LETTER A ACUTE vs A followed by COMBINING ACUTE ACCENT.
    static int \u00c1 = 4;
    static int A\u0301 = 5;

    public static void main(String[] args) {
        check(A == 1 && \u0391 == 2 && \u0430 == 3,
                "look-alike letters are distinct identifiers");
        check(\u00c1 == 4 && A\u0301 == 5,
                "composed and decomposed characters are distinct identifiers");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
