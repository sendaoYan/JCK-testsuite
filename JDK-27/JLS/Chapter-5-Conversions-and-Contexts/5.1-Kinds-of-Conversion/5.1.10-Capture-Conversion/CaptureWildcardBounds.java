/*
 * @test
 * @summary JLS 5.1.10: capture of ? super Integer has lower bound Integer, so
 *          adding an Integer is allowed; capture of ? extends Number has upper
 *          bound Number, so reading a Number is allowed; capture conversion is
 *          not applied recursively, so List<List<?>>.get(0) has type List<?>.
 * @run main CaptureWildcardBounds
 */

import java.util.ArrayList;
import java.util.List;

public class CaptureWildcardBounds {
    public static void main(String[] args) {
        List<? super Integer> li = new ArrayList<Number>();
        li.add(1);                         // allowed: lower bound Integer
        Object o = li.get(0);
        if (!o.equals(1)) throw new AssertionError("? super Integer add/get");

        List<Integer> ints = new ArrayList<Integer>();
        ints.add(5);
        List<? extends Number> ln = ints;
        Number n = ln.get(0);              // allowed: upper bound Number
        if (n.intValue() != 5) throw new AssertionError("? extends Number get");

        List<List<?>> ll = new ArrayList<List<?>>();
        ll.add(new ArrayList<String>());
        List<?> e = ll.get(0);             // type is List<?>, not recursively captured
        if (e.size() != 0) throw new AssertionError("List<List<?>> get");

        System.out.println("PASS");
    }
}
