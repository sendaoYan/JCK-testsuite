/*
 * @test
 * @summary JLS 4.8 (Java SE 8): a non-static member type of a raw type R is
 *          itself raw; its members have the erased types, so a field of the
 *          member class is of type Object when accessed through the raw
 *          enclosing type.
 * @run main RawInnerMemberType
 */

class OuterRaw<T> {
    T t;
    class Inner {
        T in;
    }
}

public class RawInnerMemberType {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        OuterRaw raw = new OuterRaw<String>();
        OuterRaw.Inner in = raw.new Inner();
        in.in = "x";
        Object v = in.in;   // raw member field type is Object
        check("x".equals(v), "raw inner field holds the value");
        check(in.getClass() == OuterRaw.Inner.class, "raw inner runtime class");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
