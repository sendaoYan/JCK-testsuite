/*
 * @test
 * @summary JLS 4.7: a nested type is reifiable if and only if each type
 *          separated by "." is reifiable; X<?>.Y<?> is reifiable, so it may be
 *          the element type of an array creation and the type after instanceof.
 * @run main NestedReifiableTypes
 */

class X<T> {
    class Y<U> {}
}

public class NestedReifiableTypes {
    public static void main(String[] args) {
        X<?>.Y<?>[] a = new X<?>.Y<?>[1];
        if (a.length != 1) throw new AssertionError("array of X<?>.Y<?>");

        X<String> x = new X<String>();
        X<String>.Y<Integer> y = x.new Y<Integer>();
        Object o = y;
        if (!(o instanceof X<?>.Y<?>)) {
            throw new AssertionError("instanceof X<?>.Y<?>");
        }
        System.out.println("PASS");
    }
}
