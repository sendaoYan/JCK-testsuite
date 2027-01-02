/*
 * @test
 * @summary JLS 4.8 (Java SE 8): the type of a static method or static field of
 *          a raw type is the same as its type in the generic declaration;
 *          a static field keeps its parameterized type even when accessed
 *          through the raw type.
 * @run main RawStaticMemberRetainsType
 */

import java.util.ArrayList;
import java.util.Collection;

class NonGenericBase {
    Collection<Number> myNumbers() { return null; }
}

abstract class RawMembersStatic<T> extends NonGenericBase implements Collection<String> {
    static Collection<NonGenericBase> cng = new ArrayList<NonGenericBase>();
}

public class RawStaticMemberRetainsType {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        NonGenericBase n = new NonGenericBase();
        RawMembersStatic.cng.add(n);
        Collection<NonGenericBase> cnn = RawMembersStatic.cng;
        check(cnn.size() == 1 && cnn.iterator().next() == n, "static field keeps Collection<NonGenericBase>");
        check(cnn == RawMembersStatic.cng, "same static field instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
