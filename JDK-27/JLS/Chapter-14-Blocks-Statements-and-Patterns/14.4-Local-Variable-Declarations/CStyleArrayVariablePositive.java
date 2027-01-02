/*
 * @test
 * @summary JLS 14.4.1 / 10.2: a local variable declaration may put bracket
 *          pairs in the VariableDeclaratorId (C-style array declarator).
 * @run main CStyleArrayVariablePositive
 */

public class CStyleArrayVariablePositive {
    public static void main(String[] args) {
        int a[] = {1, 2};
        if (a.length != 2) throw new AssertionError("a.length == " + a.length);
        if (a[0] != 1 || a[1] != 2) throw new AssertionError("elements");
        String names[] = new String[] {"x", "y", "z"};
        if (names.length != 3) throw new AssertionError("names.length == " + names.length);
        System.out.println("PASS");
    }
}
