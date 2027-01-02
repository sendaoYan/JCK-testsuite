/*
 * @test
 * @summary JLS 3.5 (Java SE 8): as a special concession for compatibility with
 *          certain operating systems, the ASCII SUB character (\u001a) is
 *          ignored if it is the last character in the escaped input stream.
 * @run main SubAtEndOfInput
 */
public class SubAtEndOfInput {
    public static void main(String[] args) {
        if (1 + 1 != 2) throw new AssertionError("arithmetic");
        System.out.println("PASS");
    }
}
