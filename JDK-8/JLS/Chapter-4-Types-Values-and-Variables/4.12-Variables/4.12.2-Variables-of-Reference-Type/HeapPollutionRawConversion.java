/*
 * @test
 * @summary JLS 4.12.2 (Java SE 8): heap pollution occurs when a variable of a
 *          parameterized type refers to an object that is not of that
 *          parameterized type; assigning a raw List holding an Integer to
 *          List<String> compiles with an unchecked warning and reading the
 *          element as String throws ClassCastException at run time.
 * @run main HeapPollutionRawConversion
 */

import java.util.ArrayList;
import java.util.List;

public class HeapPollutionRawConversion {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        List l = new ArrayList<Number>();
        l.add(Integer.valueOf(42));
        List<String> ls = l;   // unchecked warning; heap pollution
        check(ls.getClass() == ArrayList.class, "parameterization erased at run time");
        check(ls.size() == 1, "size is available without a cast");
        try {
            String s = ls.get(0);   // ClassCastException: Integer is not String
            throw new AssertionError("expected ClassCastException, got " + s);
        } catch (ClassCastException expected) {
            passed++;
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
