/*
 * @test
 * @summary JLS 3.1 (Java SE 8): Java SE 8 tracks Unicode 6.2; code points
 *          added in Unicode 6.2 have their 6.2 general category (e.g. U+20BA
 *          TURKISH LIRA SIGN is a currency symbol), while code points added
 *          in later Unicode versions (e.g. U+1F900 in Unicode 9.0) are
 *          unassigned.
 * @run main Unicode62CharacterTypes
 */

public class Unicode62CharacterTypes {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        // U+20BA TURKISH LIRA SIGN was added in Unicode 6.2 and is a currency symbol.
        check(Character.getType(0x20BA) == Character.CURRENCY_SYMBOL,
                "U+20BA is a currency symbol in Unicode 6.2");
        // U+1F900 was added in Unicode 9.0, so in Unicode 6.2 it is unassigned.
        check(Character.getType(0x1F900) == Character.UNASSIGNED,
                "U+1F900 is unassigned in Unicode 6.2");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
