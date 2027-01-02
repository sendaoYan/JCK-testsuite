/*
 * @test
 * @summary JLS 4.3.1 (Java SE 8, Example 4.3.1-2): an object is a class
 *          instance or an array; there may be many references to the same
 *          object, so state modified through one reference is observed
 *          through the other, while primitive variables are independent.
 * @run main Objects
 */

class Value {
    int val;
}

public class Objects {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        int i1 = 3;
        int i2 = i1;
        i2 = 4;
        check(i1 == 3 && i2 == 4, "primitive variables are independent");

        Value v1 = new Value();
        v1.val = 5;
        Value v2 = v1;
        v2.val = 6;
        check(v1.val == 6 && v2.val == 6, "references observe the same object state");
        check(v1 == v2, "two references to the same object compare equal");

        Object o1 = new Value();
        Object o2 = new int[3];
        check(o1 instanceof Value, "class instance is an object");
        check(o2 instanceof int[], "array is an object");
        check(new Value() != v1, "distinct objects compare unequal");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
