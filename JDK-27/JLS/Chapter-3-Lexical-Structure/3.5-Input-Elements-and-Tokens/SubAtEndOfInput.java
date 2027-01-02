/*
 * @test
 * @summary JLS 3.5: the ASCII SUB character is ignored if it is the last
 *          character in the escaped input stream; a source file ending with a
 *          raw control-Z compiles and runs normally.
 * @run main SubAtEndOfInput
 */
public class SubAtEndOfInput {
    public static void main(String[] args) {
        if (1 + 1 != 2) throw new AssertionError("arithmetic");
        System.out.println("PASS");
    }
}
