/*
 * @test
 * @summary JLS 4.12.2 (Java SE 8): aliasing a non-reifiable varargs array
 *          through an Object[] variable permits heap pollution at (1); reading
 *          the polluted element as a String throws ClassCastException at run
 *          time at (2).
 * @run main HeapPollutionVarargsAliasing
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HeapPollutionVarargsAliasing {
    static void m(List<String>... stringLists) {
        if (stringLists.length != 1) throw new AssertionError("varargs length");
        Object[] array = stringLists;
        List<Integer> tmpList = Arrays.asList(42);
        array[0] = tmpList;                // (1) no unchecked warning justified
        String s = stringLists[0].get(0);  // (2) ClassCastException at run time
        throw new AssertionError("unreachable: " + s);
    }

    public static void main(String[] args) {
        List<String> list = new ArrayList<String>();
        list.add("x");
        try {
            m(list);
            throw new AssertionError("expected ClassCastException at (2)");
        } catch (ClassCastException expected) {
            // expected: heap pollution surfaces when the element is read as String
        }
        System.out.println("PASS");
    }
}
