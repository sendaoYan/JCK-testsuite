/*
 * @test
 * @summary JLS 6.2: identifiers in field access expressions and method
 *          invocation expressions are not names, so a local variable named
 *          length or out does not interfere with args[0].length() or
 *          System.out.println(out).
 * @run main IdentifiersInMemberAccessNotNames
 */

public class IdentifiersInMemberAccessNotNames {
    public static void main(String[] args) {
        int length = 1;
        String s = "abc";
        int n = s.length();              // length here is a member identifier, not the local variable
        if (n != 3 || length != 1) throw new AssertionError("method invocation identifier");

        int out = 5;
        System.out.println(out);         // out here is a field identifier, not the local variable
        System.out.println("PASS");
    }
}
