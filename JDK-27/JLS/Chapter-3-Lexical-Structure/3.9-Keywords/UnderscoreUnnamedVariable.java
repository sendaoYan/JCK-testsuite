/*
 * @test
 * @summary JLS 3.9 + 6.1: the keyword _ may be used in place of an identifier
 *          for local variable declarations with an initializer (unnamed
 *          variables), including var and enhanced-for declarations.
 * @run main UnderscoreUnnamedVariable
 */
public class UnderscoreUnnamedVariable {
    public static void main(String[] args) {
        int _ = 1;
        var _ = 2;
        int count = 0;
        for (int _ : new int[]{10, 20}) {
            count++;
        }
        if (count != 2) throw new AssertionError("enhanced-for unnamed variable");
        System.out.println("PASS");
    }
}
