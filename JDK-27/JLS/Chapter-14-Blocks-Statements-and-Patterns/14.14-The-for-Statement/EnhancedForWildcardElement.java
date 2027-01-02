/*
 * @test
 * @summary JLS 14.14.2: for List<? extends Integer>, R is the capture variable
 *          with upper bound Integer; declaring the loop variable int unboxes
 *          each element, and var takes the upward projection Integer.
 * @run main EnhancedForWildcardElement
 */

import java.util.List;

public class EnhancedForWildcardElement {
    public static void main(String[] args) {
        List<? extends Integer> l = List.of(1, 2, 3);
        int sum = 0;
        for (int i : l) {
            sum += i;
        }
        if (sum != 6) throw new AssertionError("sum == " + sum);

        List<? extends Integer> l2 = List.of(4, 5);
        Integer last = null;
        for (var v : l2) {
            last = v;
        }
        if (last != 5) throw new AssertionError("last == " + last);
        System.out.println("PASS");
    }
}
