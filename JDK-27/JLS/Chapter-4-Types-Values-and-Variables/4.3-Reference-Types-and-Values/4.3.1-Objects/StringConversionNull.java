/*
 * @test
 * @summary JLS 4.3.1: string concatenation uses "null" if the reference is
 *          null or if the result of the reference's toString method is null.
 * @run main StringConversionNull
 */

class NullToString {
    public String toString() { return null; }
}

public class StringConversionNull {
    public static void main(String[] args) {
        if (!("" + (Object) null).equals("null")) {
            throw new AssertionError("null reference must concatenate as \"null\"");
        }
        String s = null;
        if (!("" + s).equals("null")) {
            throw new AssertionError("null String variable");
        }
        if (!("" + new NullToString()).equals("null")) {
            throw new AssertionError("null toString result must concatenate as \"null\"");
        }
        if (!("x" + new NullToString()).equals("xnull")) {
            throw new AssertionError("concat null toString result");
        }
        System.out.println("PASS");
    }
}
